package com.packwise.dto;

import com.packwise.entity.Activity;
import com.packwise.entity.Category;
import com.packwise.entity.Destination;
import io.swagger.v3.oas.annotations.media.Schema;

/** Données de référence (destinations, activités, catégories). */
public final class ReferenceDtos {
    private ReferenceDtos() {}

    @Schema(description = "Destination : pays, ville ou région, avec ses normales climatiques mensuelles")
    public record DestinationDto(Long id, String code, String name, String country, String countryCode,
                                 String region, String flag, String hemisphere, String plugType,
                                 @Schema(description = "Températures maximales moyennes, janvier à décembre (°C)") int[] climateHigh,
                                 @Schema(description = "Températures minimales moyennes, janvier à décembre (°C)") int[] climateLow,
                                 @Schema(description = "Jours de pluie par mois, janvier à décembre") int[] climateRainDays,
                                 String tips, String imageTheme) {
        public static DestinationDto from(Destination d) {
            return new DestinationDto(d.getId(), d.getCode(), d.getName(), d.getCountry(), d.getCountryCode(),
                    d.getRegion(), d.getFlag(), d.getHemisphere(), d.getPlugType(),
                    Destination.months(d.getClimateHigh()), Destination.months(d.getClimateLow()),
                    Destination.months(d.getClimateRainDays()), d.getTips(), d.getImageTheme());
        }
    }

    @Schema(description = "Photo de couverture d'une destination (Wikimedia Commons) et ses crédits")
    public record PhotoDto(String url, String author, String license, String sourcePage) {}

    @Schema(description = "Activité")
    public record ActivityDto(Long id, String code, String name, String icon) {
        public static ActivityDto from(Activity a) {
            return new ActivityDto(a.getId(), a.getCode(), a.getName(), a.getIcon());
        }
    }

    @Schema(description = "Catégorie d'objets")
    public record CategoryDto(Long id, String name, String icon) {
        public static CategoryDto from(Category c) {
            return new CategoryDto(c.getId(), c.getName(), c.getIcon());
        }
    }
}
