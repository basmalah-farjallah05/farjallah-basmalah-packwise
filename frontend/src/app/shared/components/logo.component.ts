import { Component, Input } from '@angular/core';

/** Logo PackWise (montagne + nom + slogan). */
@Component({
  selector: 'app-logo',
  template: `
    <div class="logo" [class.large]="size === 'large'">
      <svg viewBox="0 0 80 40" aria-hidden="true">
        <path d="M4 36 L28 8 L40 22 L48 14 L76 36 Z" fill="currentColor" />
        <path d="M28 8 L22 16 L28 14 L32 18 Z M48 14 L44 19 L48 18 L51 21 Z" fill="var(--gold-soft)" />
      </svg>
      <span class="name">PackWise</span>
      @if (slogan) { <span class="slogan">Prepare smarter.<br />Travel lighter.</span> }
    </div>
  `,
  styles: `
    .logo { display: flex; flex-direction: column; align-items: center; color: #fff; text-align: center; }
    svg { width: 56px; }
    .name { font-size: 1.4rem; font-weight: 700; letter-spacing: .5px; }
    .slogan { margin-top: 10px; font-size: .95rem; opacity: .9; }
    .large svg { width: 90px; } .large .name { font-size: 2.2rem; }
  `,
})
export class LogoComponent {
  @Input() size: 'normal' | 'large' = 'normal';
  @Input() slogan = false;
}
