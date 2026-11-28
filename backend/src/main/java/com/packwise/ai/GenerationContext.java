package com.packwise.ai;

import com.packwise.entity.LuggageType;
import com.packwise.entity.Season;
import java.util.List;

/**
 * Informations d'un voyage utiles à la génération de la valise.
 * Objet simple (sans JPA) : le générateur peut ainsi être testé sans base de données.
 *
 * @param destinationCode code de la destination (ex. FR-PAR)
 * @param countryCode     code ISO du pays (ex. FR), utilisé pour filtrer les documents RAG
 * @param activityCodes   codes des activités ET des types de voyage (préfixe TYPE_) : ils activent les Skills
 */
public record GenerationContext(
        String destinationCode,
        String countryCode,
        String destinationName,
        String plugType,
        Season season,
        ClimateProfile climate,
        int days,
        List<String> activityCodes,
        List<String> activityNames,
        LuggageType luggageType) {

    /** Température moyenne arrondie (affichage). */
    public int temperature() {
        return (int) Math.round(climate.mean());
    }

    /** Texte de la requête envoyée au moteur RAG : destination, saison, climat, activités, bagage. */
    public String ragQuery() {
        return String.join(" ", destinationName, season.getLabel(),
                String.join(" ", climate.conditions()).replace('_', ' '),
                String.join(" ", activityNames),
                luggageType == LuggageType.CABINE ? "bagage cabine avion liquides" : "");
    }
}
