package com.packwise.dto;

import com.packwise.entity.LuggageType;
import com.packwise.entity.TripType;
import com.packwise.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Arrays;
import java.util.List;

@Schema(description = "Profil et préférences d'un voyageur")
public record UserDto(
        Long id,
        String name,
        String email,
        @Schema(description = "Types de voyage favoris") List<TripType> preferredTripTypes,
        LuggageType luggageType,
        @Schema(example = "fr") String language) {

    public static UserDto from(User u) {
        List<TripType> types = Arrays.stream(u.getPreferredTripTypes().split(","))
                .filter(s -> !s.isBlank()).map(TripType::valueOf).toList();
        return new UserDto(u.getId(), u.getName(), u.getEmail(), types, u.getLuggageType(), u.getLanguage());
    }
}
