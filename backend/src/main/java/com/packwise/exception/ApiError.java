package com.packwise.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.Map;

/** Format unique des erreurs renvoyées par l'API. */
@Schema(description = "Erreur renvoyée par l'API")
public record ApiError(
        @Schema(example = "400") int status,
        @Schema(example = "Données invalides") String message,
        @Schema(description = "Erreurs par champ (validation)") Map<String, String> fieldErrors,
        Instant timestamp) {

    public static ApiError of(int status, String message) {
        return new ApiError(status, message, Map.of(), Instant.now());
    }
}
