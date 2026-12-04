package com.packwise.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 * Validateur personnalisé (niveau classe) : la date de fin doit être
 * postérieure ou égale à la date de début. S'applique aux objets HasDateRange.
 */
@Documented
@Constraint(validatedBy = DateRangeValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDateRange {
    String message() default "La date de fin doit être postérieure ou égale à la date de début";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
