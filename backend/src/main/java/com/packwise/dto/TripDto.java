package com.packwise.dto;

import com.packwise.ai.ClimateProfile;
import com.packwise.service.TripService;
import com.packwise.dto.ReferenceDtos.ActivityDto;
import com.packwise.dto.ReferenceDtos.DestinationDto;
import com.packwise.entity.*;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "Voyage avec la synthèse de sa valise")
public record TripDto(
        Long id,
        String title,
        DestinationDto destination,
        String city,
        LocalDate startDate,
        LocalDate endDate,
        @Schema(description = "Durée en jours (bornes incluses)") int durationDays,
        @Schema(description = "Types de voyage choisis") List<TripType> tripTypes,
        LuggageType luggageType,
        BigDecimal maxWeightKg,
        @Schema(description = "Statut calculé : BROUILLON, PLANIFIE, EN_COURS, TERMINE") TripStatus status,
        @Schema(description = "Saison déduite du mois de départ et de l'hémisphère") Season season,
        @Schema(description = "Température moyenne attendue pendant le voyage (°C)") int averageTemperature,
        @Schema(description = "Climat attendu pendant les dates du voyage et sa source") ClimateDto climate,
        List<ActivityDto> activities,
        String notes,
        @Schema(description = "Nombre total d'objets") int itemCount,
        @Schema(description = "Nombre d'objets rangés") int packedCount,
        @Schema(description = "Nombre d'objets manquants (non possédés)") int missingCount,
        @Schema(description = "Pourcentage de préparation (0-100)") int progress,
        @Schema(description = "Poids total estimé en grammes") int totalWeightGrams) {

    public static TripDto from(Trip t) {
        List<PackingItem> items = t.getItems();
        int packed = (int) items.stream().filter(PackingItem::isPacked).count();
        int progress = items.isEmpty() ? 0 : Math.round(packed * 100f / items.size());
        int missing = (int) items.stream().filter(i -> !i.isOwned()).count();
        int weight = items.stream().mapToInt(PackingItem::getTotalWeightGrams).sum();
        ClimateProfile climate = TripService.climateOf(t);
        return new TripDto(t.getId(), t.getTitle(), DestinationDto.from(t.getDestination()), t.getCity(),
                t.getStartDate(), t.getEndDate(), t.getDurationDays(), t.getTripTypes().stream().sorted().toList(), t.getLuggageType(),
                t.getMaxWeightKg(), t.getStatus(), t.getSeason(),
                (int) Math.round(climate.mean()), ClimateDto.from(climate),
                t.getActivities().stream().map(ActivityDto::from).toList(), t.getNotes(),
                items.size(), packed, missing, progress, weight);
    }

    @Schema(description = "Climat attendu pendant le voyage")
    public record ClimateDto(
            @Schema(description = "Moyenne des maximales (°C)") double avgHigh,
            @Schema(description = "Moyenne des minimales (°C)") double avgLow,
            @Schema(description = "Minimale la plus basse (°C)") double minLow,
            @Schema(description = "Jours de pluie attendus") double rainyDays,
            @Schema(description = "Conditions utilisées par les Skills : chaud, doux, froid, nuits_fraiches, gel, pluie, neige") List<String> conditions,
            @Schema(description = "Résumé lisible") String summary,
            @Schema(description = "Origine des données") String source) {
        static ClimateDto from(ClimateProfile c) {
            return new ClimateDto(c.avgHigh(), c.avgLow(), c.minLow(), c.rainyDays(),
                    List.copyOf(c.conditions()), c.summary(), c.source());
        }
    }
}
