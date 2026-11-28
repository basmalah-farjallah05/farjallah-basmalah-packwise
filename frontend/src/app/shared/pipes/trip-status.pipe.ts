import { Pipe, PipeTransform } from '@angular/core';
import { TripStatus } from '../../core/models';

const LABELS: Record<TripStatus, string> = {
  BROUILLON: 'Brouillon',
  PLANIFIE: 'Planifié',
  EN_COURS: 'En cours',
  TERMINE: 'Terminé',
};

/** Pipe personnalisé : affiche le statut d'un voyage en toutes lettres (US05). */
// ★ NOTION A3 — Second pipe personnalisé
//   Traduit le code renvoyé par l'API (EN_COURS) en texte français (« En cours »).
@Pipe({ name: 'tripStatus' })
export class TripStatusPipe implements PipeTransform {
  transform(status: TripStatus | null | undefined): string {
    return status ? LABELS[status] : '';
  }
}
