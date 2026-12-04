package com.packwise.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

/** Voyage d'un utilisateur (entité CRUD n°1). */
// ★ NOTION B4 — Entité JPA et relations
//   @Entity = une table ; @ManyToOne / @ManyToMany / @OneToMany décrivent les relations entre tables.
@Entity
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Propriétaire : un voyageur ne voit que ses propres voyages. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "destination_id")
    private Destination destination;

    @Column(nullable = false)
    private String title;

    private String city;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    /** Types de voyage (sélection multiple) : table d'association trip_type_choice. */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "trip_type_choice", joinColumns = @JoinColumn(name = "trip_id"))
    @Column(name = "trip_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private Set<TripType> tripTypes = new LinkedHashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "luggage_type", nullable = false)
    private LuggageType luggageType;

    @Column(name = "max_weight_kg", nullable = false)
    private BigDecimal maxWeightKg;

    /** true tant que le voyage est un brouillon (valise non générée). */
    @Column(nullable = false)
    private boolean draft;

    private String notes;

    /** Climat calculé pour les dates du voyage (voir ClimateService). */
    @Column(name = "climate_high")
    private BigDecimal climateHigh;
    @Column(name = "climate_low")
    private BigDecimal climateLow;
    @Column(name = "climate_min")
    private BigDecimal climateMin;
    @Column(name = "climate_rain_days")
    private BigDecimal climateRainDays;
    @Column(name = "climate_source")
    private String climateSource;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToMany
    @JoinTable(name = "trip_activity",
            joinColumns = @JoinColumn(name = "trip_id"),
            inverseJoinColumns = @JoinColumn(name = "activity_id"))
    private Set<Activity> activities = new LinkedHashSet<>();

    /** Suppression en cascade : supprimer un voyage retire aussi ses objets. */
    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PackingItem> items = new ArrayList<>();

    /** Durée en jours, bornes incluses (du 15 au 22 = 8 jours). */
    public int getDurationDays() {
        return (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }

    /** Statut calculé : Brouillon, sinon selon la date du jour (Planifié, En cours, Terminé). */
    public TripStatus getStatus() {
        return statusAt(LocalDate.now());
    }

    public TripStatus statusAt(LocalDate today) {
        if (draft) return TripStatus.BROUILLON;
        if (today.isBefore(startDate)) return TripStatus.PLANIFIE;
        if (today.isAfter(endDate)) return TripStatus.TERMINE;
        return TripStatus.EN_COURS;
    }

    public Season getSeason() {
        return Season.of(startDate, destination.getHemisphere());
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Destination getDestination() { return destination; }
    public void setDestination(Destination destination) { this.destination = destination; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public Set<TripType> getTripTypes() { return tripTypes; }
    public void setTripTypes(Set<TripType> tripTypes) { this.tripTypes = tripTypes; }
    public BigDecimal getClimateHigh() { return climateHigh; }
    public BigDecimal getClimateLow() { return climateLow; }
    public BigDecimal getClimateMin() { return climateMin; }
    public BigDecimal getClimateRainDays() { return climateRainDays; }
    public String getClimateSource() { return climateSource; }

    /** Enregistre le climat calculé pour les dates du voyage. */
    public void setClimate(BigDecimal high, BigDecimal low, BigDecimal min, BigDecimal rainDays, String source) {
        this.climateHigh = high;
        this.climateLow = low;
        this.climateMin = min;
        this.climateRainDays = rainDays;
        this.climateSource = source;
    }
    public LuggageType getLuggageType() { return luggageType; }
    public void setLuggageType(LuggageType luggageType) { this.luggageType = luggageType; }
    public BigDecimal getMaxWeightKg() { return maxWeightKg; }
    public void setMaxWeightKg(BigDecimal maxWeightKg) { this.maxWeightKg = maxWeightKg; }
    public boolean isDraft() { return draft; }
    public void setDraft(boolean draft) { this.draft = draft; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Set<Activity> getActivities() { return activities; }
    public void setActivities(Set<Activity> activities) { this.activities = activities; }
    public List<PackingItem> getItems() { return items; }
}
