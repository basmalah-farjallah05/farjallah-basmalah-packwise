import { Component, Input } from '@angular/core';

/** Carte de statistique du tableau de bord (icône + valeur + libellé). */
@Component({
  selector: 'app-stat-card',
  template: `
    <div class="card stat">
      <span class="icon" [class]="tone">{{ icon }}</span>
      <div>
        <strong>{{ value }}</strong>
        <span>{{ label }}</span>
      </div>
    </div>
  `,
  styles: `
    .stat { display: flex; align-items: center; gap: 14px; padding: 16px 18px; }
    .icon { width: 46px; height: 46px; border-radius: 14px; display: grid; place-items: center; font-size: 1.5rem; background: #e8eefb; }
    .icon.green { background: #e3f4ea; } .icon.gold { background: #fbf0d9; } .icon.red { background: #fbe4e1; }
    strong { display: block; font-size: 1.5rem; color: var(--navy); }
    span { color: var(--muted); font-size: .85rem; }
  `,
})
export class StatCardComponent {
  @Input() icon = '';
  @Input() value: string | number = '';
  @Input() label = '';
  @Input() tone: 'blue' | 'green' | 'gold' | 'red' = 'blue';
}
