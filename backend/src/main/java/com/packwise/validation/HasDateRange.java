package com.packwise.validation;

import java.time.LocalDate;

/** Objet possédant une période (utilisé par @ValidDateRange). */
public interface HasDateRange {
    LocalDate startDate();
    LocalDate endDate();
}
