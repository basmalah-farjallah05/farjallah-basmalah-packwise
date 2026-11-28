package com.packwise.dto;

import com.packwise.entity.LuggageType;
import com.packwise.entity.TripType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.util.List;

@Schema(description = "Mise à jour du profil et des préférences")
public record ProfileRequest(
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 100) String name,
        @NotNull List<TripType> preferredTripTypes,
        @NotNull(message = "Le type de bagage est obligatoire") LuggageType luggageType,
        @NotBlank @Pattern(regexp = "fr|en", message = "Langue non supportée") String language) {}
