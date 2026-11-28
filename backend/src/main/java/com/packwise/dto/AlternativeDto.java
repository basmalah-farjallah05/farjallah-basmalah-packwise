package com.packwise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Alternative proposée pour un objet manquant")
public record AlternativeDto(
        Long id,
        String name,
        String description,
        @Schema(description = "Qualités, ex. [Légère, Pratique]") List<String> qualities,
        @Schema(description = "Ce que l'on perd par rapport à l'objet d'origine") String drawback,
        int weightGrams,
        @Schema(description = "Différence de poids avec l'objet d'origine (g), négatif = plus léger") int weightDifference,
        String icon,
        @Schema(description = "Score de pertinence : nombre d'activités du voyage pour lesquelles l'alternative convient") int score,
        @Schema(description = "Explication générée à partir des règles (activités, poids)") String explanation) {}
