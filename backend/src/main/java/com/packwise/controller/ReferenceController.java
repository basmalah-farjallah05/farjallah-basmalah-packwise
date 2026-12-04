package com.packwise.controller;

import com.packwise.dto.ReferenceDtos.*;
import com.packwise.photo.PhotoService;
import com.packwise.service.ReferenceService;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@SecurityRequirements
@Tag(name = "5. Référentiel", description = "Données de référence publiques (lecture seule) et état de l'API")
public class ReferenceController {

    private final ReferenceService service;
    private final PhotoService photos;

    public ReferenceController(ReferenceService service, PhotoService photos) {
        this.service = service;
        this.photos = photos;
    }

    @GetMapping("/api/destinations")
    @Operation(summary = "Lister les destinations", description = "Pays, villes et régions disponibles avec leurs normales climatiques mensuelles, type de prise et conseils.")
    @ApiResponse(responseCode = "200", description = "Liste des destinations")
    public List<DestinationDto> destinations() {
        return service.destinations();
    }

    @GetMapping("/api/destinations/{id}/photo")
    @Operation(summary = "Photo de couverture d'une destination",
            description = "Photo libre de droits trouvée sur Wikimedia Commons (URL, auteur, licence, page source). "
                    + "Recherchée une seule fois puis mise en cache en base. 204 si aucune photo n'est disponible "
                    + "(pas d'accès Internet par exemple) : l'interface affiche alors une illustration.")
    @ApiResponse(responseCode = "200", description = "Photo et crédits")
    @ApiResponse(responseCode = "204", description = "Aucune photo disponible")
    @ApiResponse(responseCode = "404", description = "Destination introuvable")
    public ResponseEntity<PhotoDto> photo(@PathVariable Long id) {
        return photos.photoFor(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/api/activities")
    @Operation(summary = "Lister les activités", description = "Activités sélectionnables dans l'assistant (chacune reliée à un Agent Skill).")
    @ApiResponse(responseCode = "200", description = "Liste des activités")
    public List<ActivityDto> activities() {
        return service.activities();
    }

    @GetMapping("/api/categories")
    @Operation(summary = "Lister les catégories d'objets", description = "Catégories triées dans l'ordre d'affichage de la valise.")
    @ApiResponse(responseCode = "200", description = "Liste des catégories")
    public List<CategoryDto> categories() {
        return service.categories();
    }

    @GetMapping("/api/health")
    @Operation(summary = "État de l'API", description = "Permet de vérifier que l'API répond.")
    @ApiResponse(responseCode = "200", description = "API opérationnelle")
    public Map<String, String> health() {
        return Map.of("status", "UP", "application", "PackWise API");
    }
}
