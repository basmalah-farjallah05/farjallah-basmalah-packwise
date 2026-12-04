import { Component, OnInit, computed, inject, input, signal, effect } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Trip, TripStatus } from '../../core/models';
import { TripStore } from '../../core/state/trip.store';
import { TripCardComponent } from '../../shared/components/trip-card.component';
import { TripStatusPipe } from '../../shared/pipes/trip-status.pipe';

/** Mes voyages (US05) : liste, filtre par statut et recherche par destination. */
@Component({
  selector: 'app-trips-page',
  imports: [FormsModule, RouterLink, TripCardComponent, TripStatusPipe],
  template: `
    <div class="head">
      <h1 class="page-title">🧳 Mes voyages</h1>
      <a class="btn btn-primary" routerLink="/voyages/nouveau">+ Nouveau voyage</a>
    </div>

    <div class="filters">
      <input class="input" [ngModel]="search()" (ngModelChange)="search.set($event)" placeholder="Rechercher une destination…" aria-label="Rechercher" />
      <div class="status-filter">
        <button type="button" [class.on]="status() === null" (click)="status.set(null)">Tous</button>
        @for (s of statuses; track s) {
          <button type="button" [class.on]="status() === s" (click)="status.set(s)">{{ s | tripStatus }}</button>
        }
      </div>
    </div>

    @if (store.loading() && !store.loaded()) {
      <p class="spinner">Chargement…</p>
    } @else {
      <div class="list">
        @for (trip of filtered(); track trip.id) {
          <app-trip-card [trip]="trip" layout="row" (open)="open($event)" />
        } @empty {
          <div class="card empty">
            @if (store.trips().length === 0) {
              <p>Vous n'avez encore aucun voyage.</p>
              <a class="btn btn-primary" routerLink="/voyages/nouveau">+ Nouveau voyage</a>
            } @else {
              <p>Aucun voyage ne correspond à votre recherche.</p>
              <button type="button" class="btn btn-ghost" (click)="reset()">Effacer les filtres</button>
            }
          </div>
        }
      </div>
    }
  `,
  styles: `
    .head { display: flex; justify-content: space-between; align-items: center; gap: 12px; flex-wrap: wrap; }
    .head .page-title { margin: 0; }
    .filters { display: flex; gap: 12px; flex-wrap: wrap; margin: 18px 0; align-items: center; }
    .filters .input { max-width: 300px; }
    .status-filter { display: flex; gap: 6px; flex-wrap: wrap; }
    .status-filter button { border: 1px solid #d9d2c3; background: #fff; border-radius: 10px; padding: 7px 12px; cursor: pointer; font: inherit; font-size: .85rem; }
    .status-filter button.on { background: var(--navy); color: #fff; border-color: var(--navy); }
    .list { display: flex; flex-direction: column; gap: 12px; }
  `,
})
export class TripsPage implements OnInit {
  store = inject(TripStore);
  private router = inject(Router);

  /** Paramètre de requête ?q= (barre de recherche du haut), lié automatiquement par le routeur. */
  q = input<string | undefined>();

  readonly statuses: TripStatus[] = ['EN_COURS', 'PLANIFIE', 'BROUILLON', 'TERMINE'];
  readonly search = signal('');
  readonly status = signal<TripStatus | null>(null);

  /** Filtrage local, recalculé dès que la liste, la recherche ou le statut change. */
  readonly filtered = computed(() => {
    const text = normalize(this.search());
    return this.store
      .trips()
      .filter((t) => !this.status() || t.status === this.status())
      .filter((t) => !text || normalize(`${t.title} ${t.destination.name} ${t.city ?? ''}`).includes(text));
  });

  constructor() {
    // Recopie le ?q= de l'URL dans le champ de recherche
    effect(() => this.search.set(this.q() ?? ''));
  }

  ngOnInit(): void {
    this.store.load();
  }

  open(trip: Trip): void {
    this.router.navigate(['/voyages', trip.id]);
  }

  reset(): void {
    this.search.set('');
    this.status.set(null);
  }
}

function normalize(s: string): string {
  return s.toLowerCase().normalize('NFD').replace(/\p{M}/gu, '').trim();
}
