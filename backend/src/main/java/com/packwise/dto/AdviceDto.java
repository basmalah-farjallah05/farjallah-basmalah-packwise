package com.packwise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Conseils de voyage construits avec les Skills et le RAG")
public record AdviceDto(
        @Schema(description = "LOCAL = extraits documentaires sans IA générative ; LLM = synthèse rédigée par un modèle de langage") String mode,
        @Schema(description = "Synthèse rédigée par le LLM (null en mode LOCAL)") String summary,
        @Schema(description = "Conseils issus des Skills activés et de la destination") List<String> tips,
        @Schema(description = "Skills activés pour ce voyage") List<String> skills,
        @Schema(description = "Passages récupérés dans la base documentaire (RAG)") List<Source> sources,
        @Schema(description = "Message d'information (ex. erreur LLM et repli local)") String notice) {

    public record Source(String document, String section, String excerpt, double score) {}
}
