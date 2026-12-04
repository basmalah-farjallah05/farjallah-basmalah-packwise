package com.packwise.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class DateRangeValidator implements ConstraintValidator<ValidDateRange, HasDateRange> {
    @Override
    public boolean isValid(HasDateRange value, ConstraintValidatorContext context) {
        // Les dates manquantes sont signalées par @NotNull : on ne double pas l'erreur.
        if (value == null || value.startDate() == null || value.endDate() == null) return true;
        return !value.endDate().isBefore(value.startDate());
    }
}
