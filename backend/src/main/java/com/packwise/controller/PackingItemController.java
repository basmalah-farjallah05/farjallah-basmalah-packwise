package com.packwise.controller;

import com.packwise.dto.AlternativeDto;
import com.packwise.dto.ItemDto;
import com.packwise.dto.ItemRequest;
import com.packwise.exception.ApiError;
import com.packwise.service.AlternativeService;
import com.packwise.service.PackingItemService;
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

@RestController
@RequestMapping("/api")
@Tag(name = "3. Objets de la valise", description = "CRUD des objets (PackingItem), préparation et objets manquants")
@ApiResponse(responseCode = "401", description = "Non authentifié", content = @Content(schema = @Schema(implementation = ApiError.class)))
@ApiResponse(responseCode = "403", description = "Ressource d'un autre utilisateur", content = @Content(schema = @Schema(implementation = ApiError.class)))
@ApiResponse(responseCode = "404", description = "Voyage ou objet introuvable", content = @Content(schema = @Schema(implementation = ApiError.class)))
public class PackingItemController {

    private final PackingItemService itemService;
    private final AlternativeService alternativeService;

    public PackingItemController(PackingItemService itemService, AlternativeService alternativeService) {
        this.itemService = itemService;
        this.alternativeService = alternativeService;
    }

    @GetMapping("/trips/{tripId}/items")
    @Operation(summary = "Lister les objets d'un voyage", description = "Objets triés par catégorie puis par nom.")
    @ApiResponse(responseCode = "200", description = "Liste des objets")
    public List<ItemDto> list(@Parameter(description = "Identifiant du voyage", example = "1") @PathVariable Long tripId,
                              @Parameter(description = "true = uniquement les objets manquants") @RequestParam(required = false) Boolean missing) {
        return itemService.list(tripId, missing);
    }

    @PostMapping("/trips/{tripId}/items")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Ajouter un objet", description = "Ajoute un objet manuel. Refusé si le poids maximum du bagage serait dépassé.")
    @ApiResponse(responseCode = "201", description = "Objet ajouté")
    @ApiResponse(responseCode = "400", description = "Données invalides ou poids maximum dépassé", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ItemDto create(@PathVariable Long tripId, @Valid @RequestBody ItemRequest request) {
        return itemService.create(tripId, request);
    }

    @GetMapping("/items/{id}")
    @Operation(summary = "Détail d'un objet")
    @ApiResponse(responseCode = "200", description = "Objet trouvé")
    public ItemDto get(@Parameter(description = "Identifiant de l'objet") @PathVariable Long id) {
        return itemService.get(id);
    }

    @PutMapping("/items/{id}")
    @Operation(summary = "Modifier un objet", description = "Modifie nom, catégorie, quantité, poids, état. Refusé si le poids maximum serait dépassé.")
    @ApiResponse(responseCode = "200", description = "Objet modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides ou poids maximum dépassé", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ItemDto update(@PathVariable Long id, @Valid @RequestBody ItemRequest request) {
        return itemService.update(id, request);
    }

    @PatchMapping("/items/{id}/packed")
    @Operation(summary = "Cocher / décocher un objet", description = "Indique si l'objet est rangé dans la valise.")
    @ApiResponse(responseCode = "200", description = "État mis à jour")
    public ItemDto setPacked(@PathVariable Long id, @Parameter(description = "true = rangé", example = "true") @RequestParam boolean value) {
        return itemService.setPacked(id, value);
    }

    @PatchMapping("/items/{id}/owned")
    @Operation(summary = "Signaler un objet manquant / possédé", description = "value=false correspond à « Je ne l'ai pas » ; value=true annule.")
    @ApiResponse(responseCode = "200", description = "État mis à jour")
    public ItemDto setOwned(@PathVariable Long id, @Parameter(description = "false = manquant", example = "false") @RequestParam boolean value) {
        return itemService.setOwned(id, value);
    }

    @DeleteMapping("/items/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un objet")
    @ApiResponse(responseCode = "204", description = "Objet supprimé")
    public void delete(@PathVariable Long id) {
        itemService.delete(id);
    }

    @GetMapping("/items/{id}/alternatives")
    @Operation(summary = "Alternatives d'un objet",
            description = "Objets de remplacement classés selon les activités du voyage, avec leurs qualités, la différence de poids et une explication.")
    @ApiResponse(responseCode = "200", description = "Alternatives (liste vide si aucune)")
    public List<AlternativeDto> alternatives(@PathVariable Long id) {
        return alternativeService.forItem(id);
    }

    @PostMapping("/items/{id}/alternatives/{alternativeId}")
    @Operation(summary = "Choisir une alternative", description = "Remplace l'objet par l'alternative choisie (nom et poids) et le marque comme possédé.")
    @ApiResponse(responseCode = "200", description = "Objet remplacé")
    @ApiResponse(responseCode = "400", description = "L'alternative ne correspond pas à cet objet", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ItemDto choose(@PathVariable Long id, @PathVariable Long alternativeId) {
        return alternativeService.choose(id, alternativeId);
    }
}
