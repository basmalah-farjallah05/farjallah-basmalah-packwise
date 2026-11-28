package com.packwise.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Compte voyageur. Le mot de passe est stocké haché (BCrypt). */
@Entity
@Table(name = "app_user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    /** Types de voyage favoris, séparés par des virgules (ex. "AVENTURE,DETENTE"). */
    @Column(name = "preferred_trip_types", nullable = false)
    private String preferredTripTypes = "";

    @Enumerated(EnumType.STRING)
    @Column(name = "luggage_type", nullable = false)
    private LuggageType luggageType = LuggageType.CABINE;

    @Column(nullable = false, length = 5)
    private String language = "fr";

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getPreferredTripTypes() { return preferredTripTypes; }
    public void setPreferredTripTypes(String preferredTripTypes) { this.preferredTripTypes = preferredTripTypes; }
    public LuggageType getLuggageType() { return luggageType; }
    public void setLuggageType(LuggageType luggageType) { this.luggageType = luggageType; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
