package com.packwise.entity;

import java.time.LocalDate;

/** Saison d'un voyage, déduite du mois de départ et de l'hémisphère. */
public enum Season {
    HIVER("hiver"), PRINTEMPS("printemps"), ETE("été"), AUTOMNE("automne");

    private final String label;

    Season(String label) { this.label = label; }

    public String getLabel() { return label; }

    /** Saison météorologique : déc-fév = hiver, mars-mai = printemps, etc. Inversée dans l'hémisphère sud. */
    public static Season of(LocalDate date, String hemisphere) {
        int m = date.getMonthValue();
        Season north = (m == 12 || m <= 2) ? HIVER : (m <= 5) ? PRINTEMPS : (m <= 8) ? ETE : AUTOMNE;
        if (!"SUD".equalsIgnoreCase(hemisphere)) return north;
        return switch (north) {
            case HIVER -> ETE;
            case ETE -> HIVER;
            case PRINTEMPS -> AUTOMNE;
            case AUTOMNE -> PRINTEMPS;
        };
    }
}
