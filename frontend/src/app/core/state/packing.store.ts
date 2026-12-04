import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { ItemRequest, PackingItem, Trip } from '../models';
import { ItemService } from '../services/item.service';
import { TripService } from '../services/trip.service';
import { TripStore } from './trip.store';

export interface CategoryGroup {
  name: string;
  icon: string;
  items: PackingItem[];
  packed: number;
}

/**
 * État de l'écran « Ma valise » : objets du voyage, filtre et valeurs calculées
 * (pourcentage, poids, groupes par catégorie). Tout est recalculé automatiquement
 * par les computed() dès qu'un objet change.
 */
@Injectable({ providedIn: 'root' })
export class PackingStore {
  private items = inject(ItemService);
  private trips = inject(TripService);
  private tripStore = inject(TripStore);

  // ★ NOTION A8 — Gestion d'état avec Signals
  //   signal() = valeur réactive ; computed() = valeur calculée automatiquement à partir d'autres signals.
  //   Quand on coche un objet, progress, totalWeight et groups se recalculent seuls et l'écran se met à jour.
  readonly trip = signal<Trip | null>(null);
  readonly list = signal<PackingItem[]>([]);
  readonly missingOnly = signal(false);
  readonly loading = signal(false);

  readonly total = computed(() => this.list().length);
  readonly packedCount = computed(() => this.list().filter((i) => i.packed).length);
  readonly missingCount = computed(() => this.list().filter((i) => !i.owned).length);
  readonly progress = computed(() => (this.total() ? Math.round((this.packedCount() * 100) / this.total()) : 0));
  /** Poids total estimé en grammes (poids unitaire x quantité). */
  readonly totalWeight = computed(() => this.list().reduce((sum, i) => sum + i.weightGrams * i.quantity, 0));
  readonly maxWeight = computed(() => (this.trip()?.maxWeightKg ?? 0) * 1000);
  readonly overweight = computed(() => this.maxWeight() > 0 && this.totalWeight() > this.maxWeight());
  readonly ready = computed(() => this.total() > 0 && this.progress() === 100);

  /** Objets regroupés par catégorie, avec le compteur « 4 / 5 ». */
  readonly groups = computed<CategoryGroup[]>(() => {
    const map = new Map<string, CategoryGroup>();
    for (const item of this.list()) {
      if (this.missingOnly() && item.owned) continue;
      const key = item.category.name;
      if (!map.has(key)) map.set(key, { name: key, icon: item.category.icon, items: [], packed: 0 });
      const group = map.get(key)!;
      group.items.push(item);
      if (item.packed) group.packed++;
    }
    return [...map.values()];
  });

  load(tripId: number): void {
    this.loading.set(true);
    this.missingOnly.set(false);
    this.trips.get(tripId).subscribe((trip) => this.trip.set(trip));
    this.items.list(tripId).subscribe({
      next: (items) => {
        this.list.set(items);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  togglePacked(item: PackingItem): void {
    // Mise à jour optimiste : l'interface réagit immédiatement, puis on synchronise avec l'API
    this.replace({ ...item, packed: !item.packed });
    this.items.setPacked(item.id, !item.packed).subscribe({
      next: (saved) => this.afterChange(saved),
      error: () => this.replace(item), // annulation si l'API refuse
    });
  }

  setOwned(item: PackingItem, owned: boolean): Observable<PackingItem> {
    return this.items.setOwned(item.id, owned).pipe(tap((saved) => this.afterChange(saved)));
  }

  add(request: ItemRequest): Observable<PackingItem> {
    const tripId = this.trip()!.id;
    return this.items.create(tripId, request).pipe(
      tap((saved) => {
        this.list.update((l) => [...l, saved]);
        this.tripStore.refresh(tripId);
      }),
    );
  }

  update(id: number, request: ItemRequest): Observable<PackingItem> {
    return this.items.update(id, request).pipe(tap((saved) => this.afterChange(saved)));
  }

  remove(item: PackingItem): Observable<void> {
    return this.items.delete(item.id).pipe(
      tap(() => {
        this.list.update((l) => l.filter((i) => i.id !== item.id));
        this.tripStore.refresh(item.tripId);
      }),
    );
  }

  regenerate(): Observable<Trip> {
    const tripId = this.trip()!.id;
    return this.trips.generate(tripId).pipe(
      tap((trip) => {
        this.tripStore.upsert(trip);
        this.load(tripId);
      }),
    );
  }

  private afterChange(saved: PackingItem): void {
    this.replace(saved);
    this.tripStore.refresh(saved.tripId);
  }

  private replace(item: PackingItem): void {
    this.list.update((l) => l.map((i) => (i.id === item.id ? item : i)));
  }
}
