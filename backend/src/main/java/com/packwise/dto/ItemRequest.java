package com.packwise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Création / modification d'un objet de la valise")
public record ItemRequest(
        @Schema(example = "Adaptateur universel") @NotBlank(message = "Le nom est obligatoire") @Size(max = 100) String name,
        @Schema(example = "5") @NotNull(message = "La catégorie est obligatoire") Long categoryId,
        @Schema(example = "1") @NotNull @Positive(message = "La quantité doit être strictement positive") @Max(99) Integer quantity,
        @Schema(description = "Poids unitaire en grammes", example = "120")
        @NotNull @PositiveOrZero(message = "Le poids ne peut pas être négatif") @Max(30000) Integer weightGrams,
        @Schema(description = "Déjà rangé ?", example = "false") Boolean packed,
        @Schema(description = "Possédé ? (false = objet manquant)", example = "true") Boolean owned) {}
