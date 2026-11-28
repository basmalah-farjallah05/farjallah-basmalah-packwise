import { Component, OnInit, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { Trip } from '../../core/models';
import { AuthService } from '../../core/services/auth.service';
import { TripStore } from '../../core/state/trip.store';
import { LandscapeComponent } from '../../shared/components/landscape.component';
import { StatCardComponent } from '../../shared/components/stat-card.component';
import { TripCardComponent } from '../../shared/components/trip-card.component';

/** Tableau de bord (US11) : statistiques calculées par des computed() du TripStore. */
@Component({
  selector: 'app-dashboard-page',
  imports: [RouterLink, LandscapeComponent, StatCardComponent, TripCardComponent],
  template: `
    <section class="hero">
      <app-landscape theme="mountain" class="bg" />
      <div class="hero-text">
        <h1>Planifiez. Préparez. Voyagez !</h1>
        <p>Bonjour {{ auth.user()?.name }}, votre compagnon de voyage intelligent.</p>
      </div>
    </section>

    <section class="stats">
      <app-stat-card icon="🧳" [value]="store.tripCount()" label="Voyages" />
      <app-stat-card icon="✅" tone="green" [value]="store.readyCount()" label="Listes prêtes" />
      <app-stat-card icon="⭐" tone="gold" [value]="store.averageProgress() + ' %'" label="Préparation moyenne" />
      <app-stat-card icon="❗" tone="red" [value]="store.missingCount()" label="Objets manquants" />
    </section>

    <div class="section-head">
      <h2>Vos prochains voyages</h2>
      <a routerLink="/voyages">Voir tous →</a>
    </div>

    @if (store.loading() && !store.loaded()) {
      <p class="spinner">Chargement…</p>
    } @else {
      <div class="list">
        @for (trip of store.upcoming().slice(0, 3); track trip.id) {
          <app-trip-card [trip]="trip" layout="large" (open)="openTrip($event)" (openPacking)="openPacking($event)" />
        } @empty {
          <div class="card empty">
            <p>Vous n'avez pas encore de voyage prévu.</p>
            <a class="btn btn-primary" routerLink="/voyages/nouveau">+ Créer mon premier voyage</a>
          </div>
        }
      </div>
    }
  `,
  styles: `
    .hero { position: relative; height: 170px; border-radius: var(--radius); overflow: hidden; margin-bottom: 20px; box-shadow: var(--shadow); }
    .bg { position: absolute; inset: 0; }
    .hero-text { position: relative; padding: 34px 32px; color: #fff; text-shadow: 0 2px 10px rgba(15, 29, 58, .6); }
    h1 { color: #fff; margin: 0; font-family: Georgia, 'Times New Roman', serif; font-style: italic; font-size: 2rem; }
    .hero-text p { margin: 10px 0 0; }
    .stats { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 26px; }
    .section-head { display: flex; justify-content: space-between; align-items: baseline; }
    .section-head h2 { margin: 0 0 14px; font-size: 1.3rem; }
    .section-head a { font-weight: 600; text-decoration: none; }
    .list { display: flex; flex-direction: column; gap: 14px; }
    @media (max-width: 900px) { .stats { grid-template-columns: repeat(2, 1fr); } h1 { font-size: 1.5rem; } }
  `,
})
export class DashboardPage implements OnInit {
  store = inject(TripStore);
  auth = inject(AuthService);
  private router = inject(Router);

  ngOnInit(): void {
    this.store.load();
  }

  openTrip(trip: Trip): void {
    this.router.navigate(['/voyages', trip.id]);
  }

  openPacking(trip: Trip): void {
    this.router.navigate(['/voyages', trip.id, 'valise']);
  }
}
