package com.packwise.controller;

import com.packwise.dto.AuthDtos.*;
import com.packwise.dto.ProfileRequest;
import com.packwise.dto.UserDto;
import com.packwise.exception.ApiError;
import com.packwise.service.AuthService;
import com.packwise.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "1. Authentification et profil", description = "Inscription, connexion, profil et préférences")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/api/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirements   // route publique
    @Operation(summary = "Créer un compte", description = "Crée un compte voyageur et renvoie directement un jeton JWT.")
    @ApiResponse(responseCode = "201", description = "Compte créé")
    @ApiResponse(responseCode = "400", description = "Données invalides ou mots de passe différents", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "409", description = "Email déjà utilisé", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/api/auth/login")
    @SecurityRequirements
    @Operation(summary = "Se connecter", description = "Vérifie l'email et le mot de passe, puis renvoie un jeton JWT valable 24 h.")
    @ApiResponse(responseCode = "200", description = "Connexion réussie")
    @ApiResponse(responseCode = "400", description = "Champs manquants", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "401", description = "Email ou mot de passe incorrect", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/api/auth/me")
    @Operation(summary = "Profil de l'utilisateur connecté", description = "Renvoie le profil associé au jeton envoyé.")
    @ApiResponse(responseCode = "200", description = "Profil")
    @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public UserDto me() {
        return userService.me();
    }

    @PutMapping("/api/users/me")
    @Operation(summary = "Modifier mon profil et mes préférences",
            description = "Met à jour le nom, les types de voyage favoris, le bagage préféré et la langue. Ces préférences pré-remplissent l'assistant de création.")
    @ApiResponse(responseCode = "200", description = "Profil mis à jour")
    @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "401", description = "Non authentifié", content = @Content(schema = @Schema(implementation = ApiError.class)))
    public UserDto updateProfile(@Valid @RequestBody ProfileRequest request) {
        return userService.updateProfile(request);
    }
}
