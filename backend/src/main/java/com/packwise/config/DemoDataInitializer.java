package com.packwise.config;

import com.packwise.dto.TripDto;
import com.packwise.dto.TripRequest;
import com.packwise.entity.*;
import com.packwise.repository.*;
import com.packwise.service.TripService;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Crée un compte de démonstration au premier démarrage (APP_DEMO_DATA=true).
 * Les voyages sont créés avec le vrai service métier : ils sont enregistrés en base et
 * leur valise est générée exactement comme pour un utilisateur réel.
 * Compte : demo@packwise.fr / Demo1234!
 */
@Component
@ConditionalOnProperty(name = "app.demo-data", havingValue = "true")
public class DemoDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataInitializer.class);
    public static final String DEMO_EMAIL = "demo@packwise.fr";

    private final UserRepository users;
    private final DestinationRepository destinations;
    private final ActivityRepository activities;
    private final PackingItemRepository items;
    private final TripService tripService;
    private final PasswordEncoder encoder;
    private final TransactionTemplate tx;

    public DemoDataInitializer(UserRepository users, DestinationRepository destinations, ActivityRepository activities,
                               PackingItemRepository items, TripService tripService, PasswordEncoder encoder,
                               TransactionTemplate tx) {
        this.users = users;
        this.destinations = destinations;
        this.activities = activities;
        this.items = items;
        this.tripService = tripService;
        this.encoder = encoder;
        this.tx = tx;
    }

    @Override
    public void run(String... args) {
        if (users.existsByEmailIgnoreCase(DEMO_EMAIL)) return;
        tx.executeWithoutResult(status -> {
            User demo = new User();
            demo.setName("Jihane D.");
            demo.setEmail(DEMO_EMAIL);
            demo.setPasswordHash(encoder.encode("Demo1234!"));
            demo.setPreferredTripTypes("AVENTURE,CULTURE,DETENTE");
            demo.setLuggageType(LuggageType.CABINE);
            users.save(demo);

            // Le service lit l'utilisateur connecté dans le contexte de sécurité
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(demo.getId(), null, List.of()));
            try {
                LocalDate base = LocalDate.now().withDayOfMonth(1);
                TripDto japon = create("JP", "Kyoto", base.plusMonths(4).withDayOfMonth(10), 10, List.of(TripType.AVENTURE, TripType.CULTURE),
                        LuggageType.SOUTE, false, "RANDONNEE", "VISITE_CULTURELLE");
                TripDto italie = create("IT", "Amalfi", base.plusMonths(8).withDayOfMonth(15), 8, List.of(TripType.DETENTE),
                        LuggageType.CABINE, false, "PLAGE", "VISITE_CULTURELLE");
                create("MA", "Marrakech", base.plusMonths(5).withDayOfMonth(5), 5, List.of(TripType.DECOUVERTE, TripType.CULTURE),
                        LuggageType.CABINE, true, "VISITE_CULTURELLE");
                // Une partie de la valise du Japon est déjà préparée, un objet est manquant
                packFirst(japon.id(), 0.75);
                packFirst(italie.id(), 0.3);
                items.findByTripIdOrderByCategorySortOrderAscNameAsc(japon.id()).stream()
                        .filter(i -> i.getName().equals("Lampe frontale")).forEach(i -> { i.setOwned(false); i.setPacked(false); });
            } finally {
                SecurityContextHolder.clearContext();
            }
        });
        log.info("Compte de démonstration créé : {} / Demo1234!", DEMO_EMAIL);
    }

    private TripDto create(String country, String city, LocalDate start, int days, List<TripType> types,
                           LuggageType luggage, boolean draft, String... activityCodes) {
        Long destinationId = destinations.findByCodeIgnoreCase(country).orElseThrow().getId();
        List<Long> activityIds = java.util.Arrays.stream(activityCodes)
                .map(code -> activities.findByCodeIgnoreCase(code).orElseThrow().getId()).toList();
        return tripService.create(new TripRequest(null, destinationId, city, start, start.plusDays(days - 1L),
                types, luggage, null, activityIds, draft, null));
    }

    private void packFirst(Long tripId, double ratio) {
        var list = items.findByTripIdOrderByCategorySortOrderAscNameAsc(tripId);
        list.stream().limit(Math.round(list.size() * ratio)).forEach(i -> i.setPacked(true));
    }
}
