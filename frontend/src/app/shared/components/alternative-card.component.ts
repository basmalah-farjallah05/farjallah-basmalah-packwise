import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Alternative } from '../../core/models';
import { WeightPipe } from '../pipes/weight.pipe';

/** Carte d'une alternative proposée pour un objet manquant (écran « Suggestions d'alternatives »). */
@Component({
  selector: 'app-alternative-card',
  imports: [WeightPipe],
  template: `
    <article class="card alt" [class.best]="best">
      @if (best) { <span class="best-badge">Meilleur choix</span> }
      <div class="visual">{{ alternative.icon }}</div>
      <h3>{{ alternative.name }}</h3>
      <div class="qualities">
        @for (q of alternative.qualities; track q) { <span class="chip">{{ q }}</span> }
      </div>
      <p class="desc">{{ alternative.description }}</p>
      <p class="why">{{ alternative.explanation }}</p>
      <p class="weight">Poids : {{ alternative.weightGrams | weight }}
        <span [class.lighter]="alternative.weightDifference < 0">
          ({{ alternative.weightDifference > 0 ? '+' : '' }}{{ alternative.weightDifference | weight }})
        </span>
      </p>
      <button type="button" class="btn btn-primary" (click)="choose.emit(alternative)">Choisir cette option →</button>
    </article>
  `,
  styles: `
    .alt { position: relative; display: flex; flex-direction: column; align-items: center; text-align: center; padding: 20px; gap: 6px; }
    .alt.best { outline: 2px solid var(--gold-soft); }
    .best-badge { position: absolute; top: 10px; right: 10px; background: var(--gold-soft); color: var(--navy); font-size: .7rem; padding: 2px 8px; border-radius: 10px; font-weight: 600; }
    .visual { width: 100%; height: 110px; display: grid; place-items: center; font-size: 3.4rem; background: linear-gradient(180deg, #f4efe4, #fff); border-radius: 12px; }
    h3 { margin: 8px 0 2px; color: var(--navy); font-size: 1.05rem; }
    .qualities { display: flex; gap: 6px; justify-content: center; flex-wrap: wrap; }
    .chip { background: #f3efe5; border-radius: 8px; padding: 2px 8px; font-size: .72rem; }
    .desc { margin: 6px 0 0; color: var(--text); font-size: .88rem; }
    .why { margin: 0; color: var(--muted); font-size: .78rem; }
    .weight { font-size: .8rem; color: var(--muted); margin: 4px 0 8px; }
    .lighter { color: var(--green); }
    .btn { margin-top: auto; width: 100%; }
  `,
})
export class AlternativeCardComponent {
  @Input({ required: true }) alternative!: Alternative;
  @Input() best = false;
  @Output() choose = new EventEmitter<Alternative>();
}
