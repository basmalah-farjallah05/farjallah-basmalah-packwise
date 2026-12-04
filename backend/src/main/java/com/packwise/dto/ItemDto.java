package com.packwise.dto;

import com.packwise.dto.ReferenceDtos.CategoryDto;
import com.packwise.entity.ItemSource;
import com.packwise.entity.PackingItem;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Objet de la valise")
public record ItemDto(
        Long id,
        Long tripId,
        String name,
        CategoryDto category,
        int quantity,
        @Schema(description = "Poids unitaire (g)") int weightGrams,
        boolean packed,
        boolean owned,
        @Schema(description = "Origine : MANUAL, BASE, SKILL ou RAG") ItemSource source,
        @Schema(description = "Détail de l'origine (nom du skill ou du document)") String sourceDetail,
        @Schema(description = "Objet d'origine remplacé par une alternative") String replacedFrom,
        @Schema(description = "Des alternatives existent pour cet objet") boolean hasAlternatives) {

    public static ItemDto from(PackingItem i, boolean hasAlternatives) {
        return new ItemDto(i.getId(), i.getTrip().getId(), i.getName(), CategoryDto.from(i.getCategory()),
                i.getQuantity(), i.getWeightGrams(), i.isPacked(), i.isOwned(), i.getSource(),
                i.getSourceDetail(), i.getReplacedFrom(), hasAlternatives);
    }
}
