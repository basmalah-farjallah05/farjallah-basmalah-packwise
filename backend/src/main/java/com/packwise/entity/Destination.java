package com.packwise.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * Destination : un pays, une ville ou une région (ex. « Paris », « Désert du Sud tunisien »),
 * rattachée à un pays (countryCode), avec ses normales climatiques mois par mois.
 */
@Entity
public class Destination {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String code;
    private String name;
    private String country;
    @Column(name = "country_code")
    private String countryCode;
    private String region;
    private String flag;
    private String hemisphere;
    @Column(name = "plug_type")
    private String plugType;
    private Double latitude;
    private Double longitude;

    /** 12 valeurs « janvier,...,décembre » : températures max / min moyennes (°C) et jours de pluie. */
    @Column(name = "climate_high")
    private String climateHigh;
    @Column(name = "climate_low")
    private String climateLow;
    @Column(name = "climate_rain_days")
    private String climateRainDays;

    private String tips;
    @Column(name = "image_theme")
    private String imageTheme;

    // Photo de couverture (Wikimedia Commons), mise en cache par PhotoService
    @Column(name = "photo_query")
    private String photoQuery;
    @Column(name = "photo_url")
    private String photoUrl;
    @Column(name = "photo_author")
    private String photoAuthor;
    @Column(name = "photo_license")
    private String photoLicense;
    @Column(name = "photo_page")
    private String photoPage;
    @Column(name = "photo_checked_at")
    private LocalDateTime photoCheckedAt;

    /** Température maximale moyenne du mois (1 = janvier). */
    public int highOf(int month) { return monthValue(climateHigh, month); }
    /** Température minimale moyenne du mois. */
    public int lowOf(int month) { return monthValue(climateLow, month); }
    /** Nombre moyen de jours de pluie du mois. */
    public int rainDaysOf(int month) { return monthValue(climateRainDays, month); }

    private static int monthValue(String csv, int month) {
        return Integer.parseInt(csv.split(",")[month - 1].trim());
    }

    /** Liste des 12 valeurs (utile pour les DTO et le graphique). */
    public static int[] months(String csv) {
        return Arrays.stream(csv.split(",")).map(String::trim).mapToInt(Integer::parseInt).toArray();
    }

    /** Libellé complet : « Paris (France) » ou « Japon ». */
    public String getLabel() {
        return name.equals(country) ? name : name + " (" + country + ")";
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getCountry() { return country; }
    public String getCountryCode() { return countryCode; }
    public String getRegion() { return region; }
    public String getFlag() { return flag; }
    public String getHemisphere() { return hemisphere; }
    public String getPlugType() { return plugType; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public String getClimateHigh() { return climateHigh; }
    public String getClimateLow() { return climateLow; }
    public String getClimateRainDays() { return climateRainDays; }
    public String getTips() { return tips; }
    public String getImageTheme() { return imageTheme; }
    public String getPhotoQuery() { return photoQuery; }
    public String getPhotoUrl() { return photoUrl; }
    public String getPhotoAuthor() { return photoAuthor; }
    public String getPhotoLicense() { return photoLicense; }
    public String getPhotoPage() { return photoPage; }
    public LocalDateTime getPhotoCheckedAt() { return photoCheckedAt; }

    /** Enregistre le résultat de la recherche de photo (url null = aucune photo trouvée). */
    public void setPhoto(String url, String author, String license, String page) {
        this.photoUrl = url;
        this.photoAuthor = author;
        this.photoLicense = license;
        this.photoPage = page;
        this.photoCheckedAt = LocalDateTime.now();
    }
}
