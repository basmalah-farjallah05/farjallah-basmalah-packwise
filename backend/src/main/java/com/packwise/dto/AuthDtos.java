package com.packwise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

/** DTO d'authentification (regroupés dans une seule classe pour rester lisibles). */
public final class AuthDtos {
    private AuthDtos() {}

    @Schema(description = "Inscription d'un nouveau voyageur")
    public record RegisterRequest(
            @Schema(example = "Jihane D.") @NotBlank(message = "Le nom est obligatoire") @Size(max = 100) String name,
            @Schema(example = "jihane@exemple.com") @NotBlank(message = "L'email est obligatoire") @Email(message = "Email invalide") String email,
            @Schema(example = "MotDePasse1") @NotBlank @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères") String password,
            @Schema(example = "MotDePasse1") @NotBlank(message = "La confirmation est obligatoire") String confirmPassword) {}

    @Schema(description = "Connexion")
    public record LoginRequest(
            @Schema(example = "demo@packwise.fr") @NotBlank @Email(message = "Email invalide") String email,
            @Schema(example = "Demo1234!") @NotBlank(message = "Le mot de passe est obligatoire") String password) {}

    @Schema(description = "Réponse d'authentification : jeton JWT + profil")
    public record AuthResponse(
            @Schema(description = "Jeton JWT à envoyer dans l'en-tête Authorization: Bearer ...") String token,
            UserDto user) {}
}
