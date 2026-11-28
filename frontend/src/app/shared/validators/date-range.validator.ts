import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

/**
 * Validateur personnalisé (niveau groupe) : la date de fin doit être postérieure
 * ou égale à la date de début. Renvoie { dateRange: true } sinon.
 *
 * Utilisation : new FormGroup({...}, { validators: dateRangeValidator('startDate', 'endDate') })
 */
// ★ NOTION A6 — Validateur personnalisé
//   Fonction qui reçoit le groupe de champs et renvoie une erreur { dateRange: true } si la fin précède le début.
export function dateRangeValidator(startKey: string, endKey: string): ValidatorFn {
  return (group: AbstractControl): ValidationErrors | null => {
    const start = group.get(startKey)?.value;
    const end = group.get(endKey)?.value;
    if (!start || !end) return null; // "required" s'en charge
    return end < start ? { dateRange: true } : null; // dates ISO "AAAA-MM-JJ" : comparaison de chaînes correcte
  };
}
