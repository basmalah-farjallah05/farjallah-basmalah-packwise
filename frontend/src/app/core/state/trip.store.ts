import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, finalize, tap } from 'rxjs';
import { Trip, TripRequest } from '../models';
import { TripService } from '../services/trip.service';

/**
 * Gestion d'état des voyages avec des Signals.
 * Les composants lisent les signaux (trips, upcoming, stats...) et appellent les méthodes du store ;
 * après chaque création / modification / suppression, la liste est mise à jour localement,
 * donc la liste et le tableau de bord se rafraîchissent sans rechargement de page.
 */
@Injectable({ providedIn: 'root' })
export class TripStore {
  private api = inject(TripService);

  private readonly _trips = signal<Trip[]>([]);
  readonly trips = this._trips.asReadonly();
  readonly loading = signal(false);
  readonly loaded = signal(false);

  /** Voyages non terminés, du plus proche au plus lointain. */
  readonly upcoming = computed(() => this._trips().filter((t) => t.status !== 'TERMINE'));
  readonly tripCount = computed(() => this._trips().length);
  /** Valises prêtes : 100 % des objets rangés. */
  readonly readyCount = computed(() => this._trips().filter((t) => t.itemCount > 0 && t.progress === 100).length);
  readonly averageProgress = computed(() => {
    const list = this.upcoming().filter((t) => t.itemCount > 0);
    return list.length ? Math.round(list.reduce((sum, t) => sum + t.progress, 0) / list.length) : 0;
  });
  readonly missingCount = computed(() => this.upcoming().reduce((sum, t) => sum + t.missingCount, 0));
  /** Prochain voyage avec une valise (utilisé par « Ma valise intelligente »). */
  readonly nextTrip = computed(() => this.upcoming().find((t) => !!t.itemCount) ?? null);

  load(): void {
    this.loading.set(true);
    this.api
      .list()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe((trips) => {
        this._trips.set(trips);
        this.loaded.set(true);
      });
  }

  /** Vide l'état (à la déconnexion, pour ne pas montrer les voyages d'un autre compte). */
  reset(): void {
    this._trips.set([]);
    this.loaded.set(false);
  }

  create(request: TripRequest): Observable<Trip> {
    return this.api.create(request).pipe(tap((trip) => this.upsert(trip)));
  }

  update(id: number, request: TripRequest): Observable<Trip> {
    return this.api.update(id, request).pipe(tap((trip) => this.upsert(trip)));
  }

  delete(id: number): Observable<void> {
    return this.api.delete(id).pipe(tap(() => this._trips.update((list) => list.filter((t) => t.id !== id))));
  }

  /** Remplace (ou ajoute) un voyage dans la liste, puis trie par date de départ. */
  upsert(trip: Trip): void {
    this._trips.update((list) =>
      [...list.filter((t) => t.id !== trip.id), trip].sort((a, b) => a.startDate.localeCompare(b.startDate)),
    );
  }

  /** Recharge un voyage depuis l'API (après une modification de sa valise). */
  refresh(id: number): void {
    this.api.get(id).subscribe((trip) => this.upsert(trip));
  }
}
