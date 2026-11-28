import { Component, Input } from '@angular/core';

/**
 * Anneau de progression (« 90 % Préparé » sur la maquette).
 * Le cercle SVG est rempli grâce à stroke-dasharray / stroke-dashoffset.
 */
@Component({
  selector: 'app-progress-ring',
  template: `
    <div class="ring" [style.width.px]="size" [style.height.px]="size">
      <svg [attr.viewBox]="'0 0 120 120'">
        <circle cx="60" cy="60" r="52" class="track" />
        <circle cx="60" cy="60" r="52" class="bar" [class.done]="percent >= 100"
                [attr.stroke-dasharray]="circumference" [attr.stroke-dashoffset]="offset" />
      </svg>
      <div class="label">
        <strong>{{ percent }}<small>%</small></strong>
        <span>{{ label }}</span>
      </div>
    </div>
  `,
  styles: `
    .ring { position: relative; }
    svg { width: 100%; height: 100%; transform: rotate(-90deg); }
    circle { fill: none; stroke-width: 9; }
    .track { stroke: #ece6d8; }
    .bar { stroke: url(#none); stroke: var(--green); stroke-linecap: round; transition: stroke-dashoffset .5s ease; }
    .bar.done { stroke: var(--gold); }
    .label { position: absolute; inset: 0; display: grid; place-content: center; text-align: center; }
    strong { font-size: 2.1em; color: var(--navy); line-height: 1; }
    small { font-size: .55em; }
    span { font-size: .8em; color: var(--muted); }
  `,
})
export class ProgressRingComponent {
  @Input() percent = 0;
  @Input() size = 150;
  @Input() label = 'Préparé';
  readonly circumference = 2 * Math.PI * 52;

  get offset(): number {
    const p = Math.max(0, Math.min(100, this.percent));
    return this.circumference * (1 - p / 100);
  }
}
