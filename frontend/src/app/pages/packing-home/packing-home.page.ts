import { Component, OnInit, effect, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { TripStore } from '../../core/state/trip.store';

/** Entrée « Ma valise intelligente » du menu : ouvre la valise du prochain voyage. */
@Component({
  selector: 'app-packing-home-page',
  imports: [RouterLink],
  template: `
    @if (store.loaded() && !store.nextTrip()) {
      <div class="card empty">
        <h2>🎒 Ma valise intelligente</h2>
        <p>Aucun voyage à venir avec une valise. Créez un voyage pour générer votre checklist.</p>
        <a class="btn btn-primary" routerLink="/voyages/nouveau">+ Nouveau voyage</a>
      </div>
    } @else {
      <p class="spinner">Ouverture de votre prochaine valise…</p>
    }
  `,
})
export class PackingHomePage implements OnInit {
  store = inject(TripStore);
  private router = inject(Router);

  constructor() {
    // Dès que la liste est chargée, on redirige vers la valise du prochain voyage
    effect(() => {
      const next = this.store.nextTrip();
      if (this.store.loaded() && next) this.router.navigate(['/voyages', next.id, 'valise'], { replaceUrl: true });
    });
  }

  ngOnInit(): void {
    this.store.load();
  }
}
