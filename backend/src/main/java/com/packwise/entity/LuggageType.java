package com.packwise.entity;

/** Type de bagage : il fixe le poids maximum par défaut. */
public enum LuggageType {
    CABINE(10.0), SOUTE(23.0);

    private final double defaultMaxKg;

    LuggageType(double defaultMaxKg) { this.defaultMaxKg = defaultMaxKg; }

    public double getDefaultMaxKg() { return defaultMaxKg; }
}
