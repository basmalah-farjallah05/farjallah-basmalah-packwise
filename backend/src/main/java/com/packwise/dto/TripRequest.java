package com.packwise.dto;

import com.packwise.entity.LuggageType;
import com.packwise.entity.TripType;
import com.packwise.validation.HasDateRange;
import com.packwise.validation.ValidDateRange;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Corps de requête pour créer ou modifier un voyage (mêmes validations dans les deux cas). */
// ★ NOTION B5 — Validation des données et validateur personnalisé
//   @NotEmpty, @NotNull... + @ValidDateRange (annotation créée pour le projet) : une requête invalide reçoit 400.
@ValidDateRange
@Schema(description = "Création / modification d'un voyage")
public record TripRequest(
        @Schema(description = "Titre ; généré automatiquement s'il est vide", example = "Japon – Mars 2027")
        @Size(max = 120) String title,
        @Schema(description = "Identifiant de la destination", example = "1")
        @NotNull(message = "La destination est obligatoire") Long destinationId,
        @Schema(example = "Kyoto") @Size(max = 80) String city,
        @Schema(example = "2027-03-10") @NotNull(message = "La date de début est obligatoire") LocalDate startDate,
        @Schema(example = "2027-03-19") @NotNull(message = "La date de fin est obligatoire") LocalDate endDate,
        @Schema(description = "Types de voyage (un ou plusieurs)", example = "[\"AVENTURE\", \"CULTURE\"]")
        @NotEmpty(message = "Choisissez au moins un type de voyage") List<TripType> tripTypes,
        @NotNull(message = "Le type de bagage est obligatoire") LuggageType luggageType,
        @Schema(description = "Poids maximum (kg) ; 10 en cabine, 23 en soute par défaut", example = "10")
        @DecimalMin(value = "1.0", message = "Poids maximum trop faible") @DecimalMax(value = "50.0", message = "Poids maximum trop élevé")
        BigDecimal maxWeightKg,
        @Schema(description = "Identifiants des activités (au moins une)", example = "[1, 5]")
        @NotEmpty(message = "Choisissez au moins une activité") List<Long> activityIds,
        @Schema(description = "true = enregistrer en brouillon, sans générer la valise", example = "false")
        boolean draft,
        @Size(max = 500) String notes) implements HasDateRange {}
