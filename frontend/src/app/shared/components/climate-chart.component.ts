import { Component, Input, computed, signal } from '@angular/core';
import { Destination } from '../../core/models';

const MONTHS = ['J', 'F', 'M', 'A', 'M', 'J', 'J', 'A', 'S', 'O', 'N', 'D'];

/**
 * Graphique des normales climatiques d'une destination (12 mois) :
 * une barre par mois allant de la minimale à la maximale moyenne, et les jours de pluie.
 * Les mois du voyage sont mis en évidence. Composant d'affichage pur (@Input uniquement).
 */
@Component({
  selector: 'app-climate-chart',
  template: `
    <div class="chart" role="img" [attr.aria-label]="'Températures moyennes mensuelles de ' + (dest()?.name ?? '')">
      @for (m of bars(); track $index) {
        <div class="col" [class.on]="m.active" [title]="m.label">
          <span class="hi">{{ m.high }}°</span>
          <div class="track"><span class="bar" [style.bottom.%]="m.bottom" [style.height.%]="m.height"></span></div>
          <span class="lo">{{ m.low }}°</span>
          <span class="rain">{{ m.rain }}💧</span>
          <span class="m">{{ m.month }}</span>
        </div>
      }
    </div>
    <p class="legend">Barres : minimale → maximale moyenne (°C) · 💧 jours de pluie par mois · en doré : mois du voyage</p>
  `,
  styles: `
    .chart { display: grid; grid-template-columns: repeat(12, 1fr); gap: 4px; align-items: end; }
    .col { display: flex; flex-direction: column; align-items: center; gap: 2px; font-size: .68rem; color: var(--muted); }
    .track { position: relative; width: 12px; height: 90px; border-radius: 6px; background: #efe9dc; }
    .bar { position: absolute; left: 0; right: 0; border-radius: 6px; background: var(--navy-2, #1b2d57); }
    .col.on .bar { background: var(--gold, #d9a441); }
    .col.on { color: var(--navy); font-weight: 700; }
    .m { font-weight: 600; }
    .legend { font-size: .72rem; color: var(--muted); margin: 8px 0 0; }
  `,
})
export class ClimateChartComponent {
  readonly dest = signal<Destination | null>(null);
  readonly months = signal<number[]>([]);

  @Input() set destination(d: Destination | null) { this.dest.set(d); }
  /** Mois du voyage (1 = janvier) à mettre en évidence. */
  @Input() set activeMonths(m: number[]) { this.months.set(m ?? []); }

  readonly bars = computed(() => {
    const d = this.dest();
    if (!d) return [];
    const min = Math.min(...d.climateLow) - 2;
    const max = Math.max(...d.climateHigh) + 2;
    const scale = (v: number) => ((v - min) * 100) / (max - min);
    return d.climateHigh.map((high, i) => ({
      month: MONTHS[i],
      high,
      low: d.climateLow[i],
      rain: d.climateRainDays[i],
      bottom: scale(d.climateLow[i]),
      height: scale(high) - scale(d.climateLow[i]),
      active: this.months().includes(i + 1),
      label: `${d.climateLow[i]} à ${high} °C, ${d.climateRainDays[i]} jours de pluie`,
    }));
  });
}

/** Mois couverts par un voyage (dates ISO), ex. du 25/03 au 05/04 -> [3, 4]. */
export function monthsBetween(start: string, end: string): number[] {
  const result: number[] = [];
  const d = new Date(start.slice(0, 7) + '-01T00:00:00');
  const last = end.slice(0, 7);
  for (let i = 0; i < 24; i++) {
    const local = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
    if (local > last) break;
    if (!result.includes(d.getMonth() + 1)) result.push(d.getMonth() + 1);
    d.setMonth(d.getMonth() + 1);
  }
  return result;
}
