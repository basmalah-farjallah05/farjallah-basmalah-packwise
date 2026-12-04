import { Component, OnInit, inject, input, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { Alternative, PackingItem } from '../../core/models';
import { ItemService } from '../../core/services/item.service';
import { NotificationService } from '../../core/services/notification.service';
import { TripStore } from '../../core/state/trip.store';
import { AlternativeCardComponent } from '../../shared/components/alternative-card.component';

/** Suggestions d'alternatives pour un objet manquant (US10). Route : /voyages/:id/objets/:itemId/alternatives */
@Component({
  selector: 'app-alternatives-page',
  imports: [RouterLink, AlternativeCardComponent],
  template: `
    <h1 class="page-title"><a class="back" [routerLink]="['/voyages', id(), 'valise']" aria-label="Retour">←</a> ✨ Suggestions d'alternatives</h1>
    @if (item(); as item) {
      <div class="card intro">
        <span>🎒</span>
        <p>Vous ne possédez pas <strong>{{ item.name }}</strong> ? Pas de souci !<br />
          Voici quelques alternatives adaptées à votre voyage, classées selon vos activités.</p>
      </div>

      @if (loading()) {
        <p class="spinner">Recherche des alternatives…</p>
      } @else {
        <div class="grid">
          @for (alt of alternatives(); track alt.id; let first = $first) {
            <app-alternative-card [alternative]="alt" [best]="first && alt.score > 0" (choose)="choose($event)" />
          } @empty {
            <div class="card empty"><p>Aucune alternative connue pour cet objet.</p></div>
          }
        </div>
      }

      <button type="button" class="keep" (click)="keep()">← Garder l'objet dans ma liste</button>
    } @else {
      <p class="spinner">Chargement…</p>
    }
  `,
  styles: `
    .intro { display: flex; gap: 14px; align-items: center; padding: 16px 20px; margin-bottom: 18px; background: #eef3fc; }
    .intro span { font-size: 1.8rem; }
    .intro p { margin: 0; }
    .grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(240px, 1fr)); gap: 16px; }
    .keep { margin-top: 18px; background: none; border: 0; color: var(--navy); cursor: pointer; font: inherit; text-decoration: underline; }
  `,
})
export class AlternativesPage implements OnInit {
  private items = inject(ItemService);
  private tripStore = inject(TripStore);
  private notify = inject(NotificationService);
  private router = inject(Router);

  id = input.required<string>();
  itemId = input.required<string>();

  readonly item = signal<PackingItem | null>(null);
  readonly alternatives = signal<Alternative[]>([]);
  readonly loading = signal(true);

  ngOnInit(): void {
    this.items.get(+this.itemId()).subscribe((item) => this.item.set(item));
    this.items.alternatives(+this.itemId()).subscribe((list) => {
      this.alternatives.set(list);
      this.loading.set(false);
    });
  }

  /** « Choisir cette option » : l'alternative remplace l'objet dans la valise. */
  choose(alt: Alternative): void {
    this.items.chooseAlternative(+this.itemId(), alt.id).subscribe(() => {
      this.tripStore.refresh(+this.id());
      this.notify.success(`« ${alt.name} » remplace « ${this.item()?.name} » dans votre valise.`);
      this.router.navigate(['/voyages', this.id(), 'valise']);
    });
  }

  /** « Garder l'objet dans ma liste » : ne change rien (l'objet reste marqué manquant). */
  keep(): void {
    this.router.navigate(['/voyages', this.id(), 'valise']);
  }
}
