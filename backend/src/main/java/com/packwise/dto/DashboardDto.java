package com.packwise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Statistiques du tableau de bord")
public record DashboardDto(
        @Schema(description = "Nombre total de voyages") int tripCount,
        @Schema(description = "Valises prêtes (100 %)") int readyCount,
        @Schema(description = "Progression moyenne des valises non terminées (%)") int averageProgress,
        @Schema(description = "Objets manquants sur les voyages à venir") int missingCount,
        @Schema(description = "Prochains voyages (planifiés, en cours ou brouillons)") List<TripDto> upcoming) {}
