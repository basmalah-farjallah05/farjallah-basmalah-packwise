package com.packwise.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Métadonnées OpenAPI et schéma de sécurité "bearerAuth" (bouton Authorize de Swagger UI). */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI packwiseOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("PackWise API")
                        .version("1.0.0")
                        .description("""
                                API REST de PackWise, assistant intelligent de préparation des bagages.

                                **Authentification** : appelez `POST /api/auth/login` (compte de démonstration \
                                `demo@packwise.fr` / `Demo1234!`), copiez le jeton puis cliquez sur **Authorize**.

                                Codes d'erreur communs : 400 (données invalides), 401 (non authentifié), \
                                403 (ressource d'un autre utilisateur), 404 (introuvable), 500 (erreur serveur)."""))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
