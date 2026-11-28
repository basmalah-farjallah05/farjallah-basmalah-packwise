package com.packwise.service;

import com.packwise.ai.ChecklistGenerator;
import com.packwise.ai.ChecklistGenerator.GeneratedItem;
import com.packwise.ai.ChecklistGenerator.GenerationResult;
import com.packwise.ai.ClimateProfile;
import com.packwise.ai.GenerationContext;
import com.packwise.climate.ClimateService;
import com.packwise.dto.TripDto;
import com.packwise.dto.TripRequest;
import com.packwise.entity.*;
import com.packwise.exception.ForbiddenException;
import com.packwise.exception.NotFoundException;
import com.packwise.repository.*;
import com.packwise.security.CurrentUser;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.format.TextStyle;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Logique métier des voyages : CRUD, contrôle du propriétaire et génération de la valise. */
@Service
public class TripService {

    private final TripRepository trips;
    private final DestinationRepository destinations;
    private final ActivityRepository activities;
    private final CategoryRepository categories;
    private final PackingItemRepository items;
    private final ChecklistGenerator generator;
    private final CurrentUser currentUser;
    private final ClimateService climate;

    public TripService(TripRepository trips, DestinationRepository destinations, ActivityRepository activities,
                       CategoryRepository categories, PackingItemRepository items,
                       ChecklistGenerator generator, CurrentUser currentUser, ClimateService climate) {
        this.trips = trips;
        this.destinations = destinations;
        this.activities = activities;
        this.categories = categories;
        this.items = items;
        this.generator = generator;
        this.currentUser = currentUser;
        this.climate = climate;
    }

    /** Liste des voyages de l'utilisateur, filtrable par statut et par texte (destination, titre, ville). */
    @Transactional(readOnly = true)
    public List<TripDto> list(TripStatus status, String query) {
        String q = normalize(query);
        return trips.findByUserIdOrderByStartDateAsc(currentUser.id()).stream()
                .filter(t -> status == null || t.getStatus() == status)
                .filter(t -> q.isEmpty() || normalize(t.getTitle() + " " + t.getDestination().getName() + " "
                        + t.getDestination().getCountry() + " "
                        + Objects.toString(t.getCity(), "")).contains(q))
                .map(TripDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TripDto get(Long id) {
        return TripDto.from(findOwned(id));
    }

    // ★ NOTION B3 — Couche service et transactions
    //   La logique métier est ici. @Transactional : tout est enregistré, ou rien en cas d'erreur.
    @Transactional
    public TripDto create(TripRequest req) {
        Trip trip = new Trip();
        trip.setUser(currentUser.get());
        apply(trip, req);
        trips.save(trip);
        // Un voyage créé par l'assistant est "Planifié" et sa valise est générée immédiatement
        if (!trip.isDraft()) regenerate(trip);
        return TripDto.from(trip);
    }

    @Transactional
    public TripDto update(Long id, TripRequest req) {
        Trip trip = findOwned(id);
        boolean wasDraft = trip.isDraft();
        apply(trip, req);
        // Un brouillon qui devient un vrai voyage reçoit sa valise
        if (wasDraft && !trip.isDraft()) regenerate(trip);
        return TripDto.from(trip);
    }

    @Transactional
    public void delete(Long id) {
        // Les objets sont supprimés en cascade (JPA + ON DELETE CASCADE)
        trips.delete(findOwned(id));
    }

    /** Régénère la valise : les objets ajoutés à la main ne sont ni supprimés ni dupliqués. */
    @Transactional
    public TripDto generate(Long id) {
        Trip trip = findOwned(id);
        trip.setDraft(false);
        regenerate(trip);
        return TripDto.from(trip);
    }

    /** Vérifie que le voyage existe (404) et appartient à l'utilisateur connecté (403). */
    public Trip findOwned(Long id) {
        Trip trip = trips.findById(id).orElseThrow(() -> new NotFoundException("Voyage introuvable"));
        if (!trip.getUser().getId().equals(currentUser.id())) {
            throw new ForbiddenException("Ce voyage appartient à un autre utilisateur");
        }
        return trip;
    }

    /** Contexte de génération : destination, climat des dates du voyage, durée, activités et types de voyage. */
    public static GenerationContext contextOf(Trip trip) {
        Destination d = trip.getDestination();
        List<String> codes = new ArrayList<>(trip.getActivities().stream().map(Activity::getCode).toList());
        trip.getTripTypes().forEach(t -> codes.add("TYPE_" + t.name()));   // les types de voyage activent aussi des Skills
        return new GenerationContext(d.getCode(), d.getCountryCode(), d.getName(), d.getPlugType(), trip.getSeason(),
                climateOf(trip), trip.getDurationDays(), codes,
                trip.getActivities().stream().map(Activity::getName).toList(),
                trip.getLuggageType());
    }

    /** Climat enregistré sur le voyage (ou recalculé à partir des normales pour un ancien voyage). */
    public static ClimateProfile climateOf(Trip trip) {
        if (trip.getClimateHigh() == null) {
            return ClimateService.fromNormals(trip.getDestination(), trip.getStartDate(), trip.getEndDate());
        }
        return new ClimateProfile(trip.getClimateHigh().doubleValue(), trip.getClimateLow().doubleValue(),
                trip.getClimateMin().doubleValue(), trip.getClimateRainDays().doubleValue(),
                trip.getDurationDays(), trip.getClimateSource());
    }

    // ------------------------------------------------------------------

    private void regenerate(Trip trip) {
        // On retire les anciens objets générés automatiquement, on garde les objets manuels
        trip.getItems().removeIf(i -> i.getSource() != ItemSource.MANUAL);
        Set<String> manualNames = new HashSet<>();
        trip.getItems().forEach(i -> manualNames.add(i.getName().toLowerCase()));

        GenerationResult result = generator.generate(contextOf(trip));
        for (GeneratedItem g : result.items()) {
            if (manualNames.contains(g.name().toLowerCase())) continue;   // pas de doublon avec un objet manuel
            PackingItem item = new PackingItem();
            item.setTrip(trip);
            item.setName(g.name());
            item.setCategory(categories.findByNameIgnoreCase(g.category())
                    .orElseThrow(() -> new IllegalStateException("Catégorie inconnue : " + g.category())));
            item.setQuantity(g.quantity());
            item.setWeightGrams(g.weightGrams());
            item.setSource(g.source());
            item.setSourceDetail(g.sourceDetail());
            trip.getItems().add(item);
        }
        items.flush();
    }

    private void apply(Trip trip, TripRequest req) {
        Destination destination = destinations.findById(req.destinationId())
                .orElseThrow(() -> new NotFoundException("Destination introuvable"));
        Set<Activity> acts = new LinkedHashSet<>();
        for (Long activityId : req.activityIds()) {
            acts.add(activities.findById(activityId).orElseThrow(() -> new NotFoundException("Activité introuvable : " + activityId)));
        }
        trip.setDestination(destination);
        trip.setActivities(acts);
        trip.setCity(blankToNull(req.city()));
        trip.setStartDate(req.startDate());
        trip.setEndDate(req.endDate());
        trip.setTripTypes(new LinkedHashSet<>(req.tripTypes()));
        trip.setLuggageType(req.luggageType());
        trip.setMaxWeightKg(req.maxWeightKg() != null ? req.maxWeightKg()
                : BigDecimal.valueOf(req.luggageType().getDefaultMaxKg()));
        trip.setDraft(req.draft());
        trip.setNotes(blankToNull(req.notes()));
        // Climat réel des dates du voyage (Open-Meteo) ou normales climatiques, enregistré sur le voyage
        ClimateProfile c = climate.forTrip(destination, req.startDate(), req.endDate());
        trip.setClimate(BigDecimal.valueOf(c.avgHigh()), BigDecimal.valueOf(c.avgLow()), BigDecimal.valueOf(c.minLow()),
                BigDecimal.valueOf(c.rainyDays()), c.source());
        trip.setTitle(req.title() == null || req.title().isBlank() ? defaultTitle(destination, req) : req.title().trim());
    }

    /** Titre par défaut : "Japon – Mars 2027". */
    private static String defaultTitle(Destination d, TripRequest req) {
        String month = req.startDate().getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH);
        return d.getName() + " – " + Character.toUpperCase(month.charAt(0)) + month.substring(1) + " " + req.startDate().getYear();
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private static String normalize(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s.toLowerCase().trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }
}
