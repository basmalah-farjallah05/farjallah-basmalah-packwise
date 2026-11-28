import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

/** Validateur personnalisé : deux champs doivent être identiques (mot de passe / confirmation). */
export function matchValidator(key: string, confirmKey: string): ValidatorFn {
  return (group: AbstractControl): ValidationErrors | null => {
    const a = group.get(key)?.value;
    const b = group.get(confirmKey)?.value;
    return a && b && a !== b ? { mismatch: true } : null;
  };
}
