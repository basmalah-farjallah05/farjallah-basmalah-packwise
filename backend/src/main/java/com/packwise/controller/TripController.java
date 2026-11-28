package com.packwise.controller;

import com.packwise.dto.AdviceDto;
import com.packwise.dto.DashboardDto;
import com.packwise.dto.TripDto;
import com.packwise.dto.TripRequest;
import com.packwise.entity.TripStatus;
import com.packwise.exception.ApiError;
import com.packwise.service.AdviceService;
import com.packwise.service.DashboardService;
import com.packwise.service.TripService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

// ★ NOTION B1 — Contrôleur REST
//   @RestController + @GetMapping/@PostMapping... : chaque méthode répond à une URL et renvoie du JSON.
//   Le contrôleur reste mince : il délègue tout le travail au TripService.
@RestController
@RequestMapping("/api")
@Tag(name = "2. Voyages", description = "CRUD des voyages de l'utilisateur connecté, génération de la valise et conseils")
@ApiResponse(responseCode = "401", description = "Non authentifié", content = @Content(schema = @Schema(implementation = ApiError.class)))
public class TripController {

    private final TripService tripService;
    private final DashboardService dashboardService;
    private final AdviceService adviceService;

    public TripController(TripService tripService, DashboardService dashboardService, AdviceService adviceService) {
        this.tripService = tripService;
        this.dashboardService = dashboardService;
        this.adviceService = adviceService;
    }

    // ★ NOTION B2 — Documentation Swagger / OpenAPI
    //   @Operation, @ApiResponse, @Parameter : ces annotations produisent la page Swagger (http://localhost:8080/swagger).
    @GetMapping("/trips")
    @Operation(summary = "Lister mes voyages", description = "Renvoie uniquement les voyages de l'utilisateur connecté, triés par date de départ.")
    @ApiResponse(responseCode = "200", description = "Liste des voyages")
    public List<TripDto> list(
            @Parameter(description = "Filtre par statut") @RequestParam(required = false) TripStatus status,
            @Parameter(description = "Recherche dans le titre, la destination ou la ville", example = "japon") @RequestParam(required = false) String q) {
        return tripService.list(status, q);
    }

    @GetMapping("/trips/{id}")
    @Operation(summary = "Détail d'un voyage", description = "Voyage avec la synthèse de sa valise (progression, poids).")
    @ApiResponse(responseCode = "200", description = "Voyage trouvé")
    @ApiResponse(responseCode = "403", description = "Voyage d'un autre utilisateur", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Voyage introuvable", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public TripDto get(@Parameter(description = "Identifiant du voyage", example = "1") @PathVariable Long id) {
        return tripService.get(id);
    }

    @PostMapping("/trips")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un voyage",
            description = "Enregistre le voyage au statut « Planifié » et génère sa valise (Skills + RAG). Avec draft=true, le voyage est un brouillon sans valise.")
    @ApiResponse(responseCode = "201", description = "Voyage créé")
    @ApiResponse(responseCode = "400", description = "Données invalides (ex. date de fin avant la date de début, aucune activité)", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Destination ou activité introuvable", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public TripDto create(@Valid @RequestBody TripRequest request) {
        return tripService.create(request);
    }

    @PutMapping("/trips/{id}")
    @Operation(summary = "Modifier un voyage", description = "Applique les mêmes validations que la création. La valise existante est conservée.")
    @ApiResponse(responseCode = "200", description = "Voyage modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "403", description = "Voyage d'un autre utilisateur", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Voyage introuvable", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public TripDto update(@PathVariable Long id, @Valid @RequestBody TripRequest request) {
        return tripService.update(id, request);
    }

    @DeleteMapping("/trips/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un voyage", description = "Supprime le voyage et tous les objets de sa valise.")
    @ApiResponse(responseCode = "204", description = "Voyage supprimé")
    @ApiResponse(responseCode = "403", description = "Voyage d'un autre utilisateur", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Voyage introuvable", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public void delete(@PathVariable Long id) {
        tripService.delete(id);
    }

    @PostMapping("/trips/{id}/generate")
    @Operation(summary = "(Re)générer la valise",
            description = "Recalcule les objets proposés par les Skills et le RAG. Les objets ajoutés à la main sont conservés et ne sont pas dupliqués.")
    @ApiResponse(responseCode = "200", description = "Valise générée")
    @ApiResponse(responseCode = "403", description = "Voyage d'un autre utilisateur", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Voyage introuvable", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public TripDto generate(@PathVariable Long id) {
        return tripService.generate(id);
    }

    @GetMapping("/trips/{id}/advice")
    @Operation(summary = "Conseils de voyage (Skills + RAG)",
            description = "Renvoie les conseils des Skills activés, les passages documentaires récupérés (RAG) avec leur score, et une synthèse LLM si une clé est configurée (sinon mode LOCAL).")
    @ApiResponse(responseCode = "200", description = "Conseils")
    @ApiResponse(responseCode = "403", description = "Voyage d'un autre utilisateur", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "404", description = "Voyage introuvable", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public AdviceDto advice(@PathVariable Long id) {
        return adviceService.forTrip(id);
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Tableau de bord", description = "Nombre de voyages, valises prêtes, progression moyenne, objets manquants et prochains voyages.")
    @ApiResponse(responseCode = "200", description = "Statistiques")
    public DashboardDto dashboard() {
        return dashboardService.get();
    }
}
