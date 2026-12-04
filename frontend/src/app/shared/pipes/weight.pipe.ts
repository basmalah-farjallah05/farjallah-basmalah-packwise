import { Pipe, PipeTransform } from '@angular/core';

/**
 * Pipe personnalisé : convertit un poids en grammes en texte lisible.
 *   850   -> "850 g"
 *   7200  -> "7,2 kg"
 *   10000 -> "10 kg"
 */
// ★ NOTION A3 — Pipe personnalisé
//   Dans un template : {{ 7200 | weight }} affiche « 7,2 kg ». Un pipe transforme une valeur pour l'affichage.
@Pipe({ name: 'weight' })
export class WeightPipe implements PipeTransform {
  transform(grams: number | null | undefined): string {
    if (grams == null || isNaN(grams)) return '—';
    if (Math.abs(grams) < 1000) return `${Math.round(grams)} g`;
    const kg = Math.round(grams / 100) / 10; // une décimale
    return `${kg.toLocaleString('fr-FR')} kg`;
  }
}
