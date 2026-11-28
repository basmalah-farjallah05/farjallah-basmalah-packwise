package com.packwise.ai;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Climat attendu à destination pendant les dates du voyage.
 *
 * @param avgHigh   moyenne des températures maximales (°C)
 * @param avgLow    moyenne des températures minimales (°C)
 * @param minLow    température minimale la plus basse de la période (°C)
 * @param rainyDays nombre de jours de pluie attendus pendant le voyage
 * @param days      nombre de jours pris en compte
 * @param source    origine des données (normales climatiques, observations ou prévisions Open-Meteo)
 */
public record ClimateProfile(double avgHigh, double avgLow, double minLow, double rainyDays, int days, String source) {

    /** Température moyenne (jour et nuit). */
    public double mean() {
        return (avgHigh + avgLow) / 2;
    }

    /**
     * Conditions climatiques utilisées par les Skills (colonne « Condition » des SKILL.md).
     * Plusieurs conditions peuvent être vraies en même temps : un désert est « chaud » le jour
     * et a des « nuits_fraiches ».
     */
    public Set<String> conditions() {
        Set<String> c = new LinkedHashSet<>();
        if (avgHigh >= 24) c.add("chaud");
        if (mean() >= 10 && mean() < 22) c.add("doux");
        if (mean() < 12) c.add("froid");
        if (avgLow < 10) c.add("nuits_fraiches");
        if (minLow <= 2) c.add("gel");
        // Précipitations fréquentes (au moins 1 jour sur 4) : pluie, ou neige s'il gèle même le jour
        if (rainyDays >= 1 && rainyDays / Math.max(1, days) >= 0.25) c.add(avgHigh <= 2 ? "neige" : "pluie");
        return c;
    }

    /** Résumé lisible : « 8 à 15 °C, 3 jours de pluie probables ». */
    public String summary() {
        long rain = Math.round(rainyDays);
        String pluie = rain == 0 ? "pas de pluie attendue" : rain + (rain == 1 ? " jour" : " jours") + " de pluie probable" + (rain > 1 ? "s" : "");
        return Math.round(avgLow) + " à " + Math.round(avgHigh) + " °C, " + pluie;
    }
}
