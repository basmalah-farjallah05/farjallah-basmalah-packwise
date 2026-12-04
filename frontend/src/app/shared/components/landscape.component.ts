import { Component, Input } from '@angular/core';

interface Palette {
  sky: [string, string];
  sun: string;
  far: string;
  near: string;
  ground: string;
  snow?: boolean;
  /** Masque les collines du premier plan (villes, mer, désert plat...). */
  flat?: boolean;
  extra?: string;
}

/**
 * Palettes des illustrations : une par « thème » de destination (colonne image_theme en base).
 * Chaque thème ajoute un élément reconnaissable (tour Eiffel, Big Ben, pyramides, aurores...).
 */
const PALETTES: Record<string, Palette> = {
  blossom: { sky: ['#a9c4e8', '#f6dcd2'], sun: '#fff4e0', far: '#8ea3c9', near: '#5b6f99', ground: '#3d5a80', snow: true, extra: 'blossom' },
  coast: { sky: ['#7fb6e3', '#fdf1d6'], sun: '#ffe9a8', far: '#9db7a5', near: '#6f8f6a', ground: '#2f7fb0', extra: 'houses' },
  desert: { sky: ['#f4a259', '#fbe3b4'], sun: '#fff1c1', far: '#d98f4e', near: '#c0703a', ground: '#e0a15e', flat: true, extra: 'dunes' },
  mountain: { sky: ['#6f9bd1', '#fde7c5'], sun: '#fff4d6', far: '#7d93b8', near: '#40557d', ground: '#2c4a6e', snow: true, extra: 'pines' },
  snow: { sky: ['#b9d3ee', '#f4f8fc'], sun: '#ffffff', far: '#c7d5e6', near: '#8aa1bd', ground: '#e9f0f7', snow: true, extra: 'pines' },
  tropical: { sky: ['#5cc3c0', '#ffe0a3'], sun: '#fff3c4', far: '#3f9a7a', near: '#2a7a5d', ground: '#1fa0a8', flat: true, extra: 'palm' },
  city: { sky: ['#1f2f5a', '#f2a65a'], sun: '#ffd58a', far: '#3b4a73', near: '#26345a', ground: '#1b2547', flat: true, extra: 'city' },
  countryside: { sky: ['#9ccbf0', '#fff3d6'], sun: '#fff6cf', far: '#93b77f', near: '#5f8f4e', ground: '#7aa35e' },
  night: { sky: ['#0f1d3a', '#e59a55'], sun: '#ffd28a', far: '#2b3d66', near: '#18264a', ground: '#101b36', snow: true },
  paris: { sky: ['#f0b8a6', '#fde9d2'], sun: '#fff3dc', far: '#c9a9b6', near: '#9c8aa6', ground: '#6d6a8f', flat: true, extra: 'eiffel' },
  london: { sky: ['#8fa3b8', '#e7e2da'], sun: '#f4efe4', far: '#9aa6b5', near: '#6f7c8e', ground: '#4f6f8f', flat: true, extra: 'bigben' },
  santorini: { sky: ['#5fa8e0', '#e8f3fb'], sun: '#ffffff', far: '#d9c9b0', near: '#c4ad8c', ground: '#1f6fb2', flat: true, extra: 'santorini' },
  amsterdam: { sky: ['#9cc3e6', '#f7efe0'], sun: '#fff6dc', far: '#a7b9c9', near: '#7d93a8', ground: '#3f6f8f', flat: true, extra: 'canal' },
  istanbul: { sky: ['#e98b5c', '#fbe0b8'], sun: '#ffe7b0', far: '#b9846b', near: '#8a5a4a', ground: '#2f5d7c', flat: true, extra: 'mosque' },
  fjord: { sky: ['#8fb4d6', '#eef4f8'], sun: '#ffffff', far: '#6f8aa3', near: '#3e5a70', ground: '#2a5f7a', flat: true, extra: 'fjord' },
  aurora: { sky: ['#071330', '#23406b'], sun: '#e8f1ff', far: '#3a557e', near: '#26406a', ground: '#dfe9f5', snow: true, extra: 'aurora' },
  pyramids: { sky: ['#f6b26b', '#fdebc8'], sun: '#fff2cf', far: '#e2b07a', near: '#d39a5f', ground: '#e8bd82', flat: true, extra: 'pyramids' },
  savanna: { sky: ['#f08a4b', '#fcd9a0'], sun: '#ffe2a0', far: '#c98b5a', near: '#a8763f', ground: '#c8a15a', flat: true, extra: 'savanna' },
  ricefield: { sky: ['#8fd0c8', '#fbf0cf'], sun: '#fff5d0', far: '#5fae78', near: '#3f8f5a', ground: '#4f9e5f', flat: true, extra: 'terraces' },
  halong: { sky: ['#9fcfd6', '#f3efe0'], sun: '#fffbe8', far: '#7fa79c', near: '#4f7d70', ground: '#3a8c95', flat: true, extra: 'karst' },
  dubai: { sky: ['#f2a65a', '#fde3bd'], sun: '#fff0c8', far: '#d79a63', near: '#b57c4c', ground: '#d8a66e', flat: true, extra: 'burj' },
  newyork: { sky: ['#2b3f6e', '#f0a76a'], sun: '#ffd89a', far: '#3e4f7a', near: '#2a385f', ground: '#1d2a4c', flat: true, extra: 'skyline' },
  machupicchu: { sky: ['#9bc4e2', '#f4f1e4'], sun: '#ffffff', far: '#7f9f88', near: '#4f7d5a', ground: '#5f8f5a', flat: true, extra: 'machupicchu' },
  glacier: { sky: ['#a8cbe8', '#f2f7fb'], sun: '#ffffff', far: '#9fb4c8', near: '#6d86a0', ground: '#4a7fa3', snow: true, flat: true, extra: 'glacier' },
};

/**
 * Illustration SVG d'une destination (paysage + monument), générée à partir d'une palette.
 * Sert d'image de secours quand aucune photo n'est disponible (pas d'Internet, par exemple).
 * Composant réutilisable : <app-landscape theme="paris" />
 */
@Component({
  selector: 'app-landscape',
  template: `
    <svg viewBox="0 0 400 220" preserveAspectRatio="xMidYMid slice" role="img" [attr.aria-label]="'Illustration ' + theme">
      <defs>
        <linearGradient [attr.id]="gid" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0" [attr.stop-color]="p.sky[0]" />
          <stop offset="1" [attr.stop-color]="p.sky[1]" />
        </linearGradient>
      </defs>
      <rect width="400" height="220" [attr.fill]="'url(#' + gid + ')'" />
      <circle cx="300" cy="62" r="24" [attr.fill]="p.sun" opacity="0.9" />
      @if (p.extra === 'aurora') {
        <g fill="none" stroke-linecap="round" opacity="0.75">
          <path d="M-10 70 Q80 20 170 60 T400 40" stroke="#57e6a8" stroke-width="14" />
          <path d="M-10 92 Q100 50 200 84 T410 66" stroke="#3fc6c9" stroke-width="8" opacity="0.7" />
          <path d="M40 40 Q140 0 250 34" stroke="#9b7bff" stroke-width="5" opacity="0.5" />
        </g>
        <g fill="#ffffff"><circle cx="40" cy="20" r="1.4" /><circle cx="120" cy="30" r="1" /><circle cx="210" cy="14" r="1.2" /><circle cx="350" cy="24" r="1" /><circle cx="380" cy="90" r="1.3" /></g>
      }
      @if (p.flat) {
        <polygon points="0,168 70,150 150,164 230,146 310,160 400,148 400,220 0,220" [attr.fill]="p.far" />
      } @else {
        <polygon points="0,150 60,92 110,128 170,70 230,124 290,86 350,118 400,96 400,220 0,220" [attr.fill]="p.far" />
      }
      @if (p.snow && !p.flat) {
        <polygon points="170,70 155,84 165,82 172,88 180,82 186,86" fill="#ffffff" opacity="0.9" />
        <polygon points="290,86 279,96 288,95 294,100 300,95" fill="#ffffff" opacity="0.85" />
      }
      @if (!p.flat) {
        <polygon points="0,170 80,120 140,160 210,112 280,158 340,130 400,150 400,220 0,220" [attr.fill]="p.near" />
      }
      @switch (p.extra) {
        @case ('dunes') {
          <path d="M0 160 Q90 120 190 158 T400 150 V220 H0Z" fill="#eaa865" />
          <path d="M0 185 Q100 150 200 182 T400 176 V220 H0Z" fill="#f1b873" />
          <g fill="#6b4a2f"><path d="M300 168 q6 -10 12 0 l2 -6 q4 -3 6 2 l-2 4 h4 v8 h-2 v-6 h-14 v6 h-2Z" /></g>
        }
        @case ('palm') {
          <path d="M0 176 Q200 160 400 176 V220 H0Z" fill="#f3dca6" />
          <g transform="translate(70 0)">
            <path d="M70 200 Q76 160 66 130" stroke="#3b2f2f" stroke-width="4" fill="none" />
            <path d="M66 130 q-24 -6 -36 8 M66 130 q22 -10 36 4 M66 130 q-8 -20 -28 -22 M66 130 q12 -18 30 -16" stroke="#2f7d4f" stroke-width="5" fill="none" stroke-linecap="round" />
          </g>
          <g transform="translate(-80 0)">
            <path d="M340 196 Q346 166 334 144" stroke="#3b2f2f" stroke-width="3" fill="none" />
            <path d="M334 144 q-20 -4 -30 6 M334 144 q18 -8 30 4 M334 144 q-6 -16 -22 -18" stroke="#2f7d4f" stroke-width="4" fill="none" stroke-linecap="round" />
          </g>
        }
        @case ('city') {
          <path d="M150 190 v-40 h18 v40 M172 190 v-60 h16 v60 M192 190 v-30 h22 v30 M218 190 v-52 h14 v52 M236 190 v-36 h20 v36" fill="#0f1730" />
        }
        @case ('houses') {
          <path d="M110 186 Q160 150 230 160 Q270 166 300 186Z" fill="#6f8f6a" />
          <g fill="#f6efe2"><rect x="140" y="160" width="18" height="16" /><rect x="162" y="152" width="16" height="24" /><rect x="182" y="158" width="22" height="18" /><rect x="208" y="164" width="16" height="12" /><rect x="228" y="166" width="18" height="12" /></g>
          <g fill="#c4673f"><path d="M138 160 l11 -7 11 7Z" /><path d="M160 152 l10 -7 10 7Z" /><path d="M180 158 l13 -7 13 7Z" /></g>
          <path d="M290 182 h26 l-4 5 h-18Z" fill="#ffffff" /><path d="M302 182 v-18 l10 14Z" fill="#ffffff" />
        }
        @case ('blossom') {
          <path d="M190 186 v-34 M226 186 v-34 M180 152 h56 M174 144 h68" stroke="#b23a3a" stroke-width="6" />
          <g fill="#f4a7c0" opacity="0.95"><circle cx="40" cy="168" r="18" /><circle cx="62" cy="160" r="14" /><circle cx="360" cy="166" r="20" /><circle cx="338" cy="172" r="12" /></g>
        }
        @case ('pines') {
          <g fill="#1f3b52"><polygon points="40,190 52,150 64,190" /><polygon points="62,190 72,160 82,190" /><polygon points="330,190 344,146 358,190" /><polygon points="356,190 366,164 376,190" /></g>
        }
        @case ('eiffel') {
          <g fill="#7c7ea3"><rect x="0" y="160" width="60" height="30" /><rect x="64" y="168" width="50" height="22" /><rect x="330" y="164" width="70" height="26" /></g>
          <g fill="#2a2d4f" transform="translate(-90 0)">
            <path d="M258 188 L278 148 L302 148 L322 188 L310 188 Q290 160 270 188 Z" />
            <path d="M276 148 L285 108 L295 108 L304 148 Z" />
            <path d="M285 108 L289 46 L291 46 L295 108 Z" />
            <path d="M289.4 46 L290 24 L290.6 46 Z" />
            <rect x="270" y="145" width="40" height="5" /><rect x="281" y="105" width="18" height="4" />
          </g>
        }
        @case ('bigben') {
          <g transform="translate(-60 0)">
          <g fill="#2f3d52">
            <rect x="150" y="140" width="150" height="50" />
            <path d="M150 140 v-10 l6 -8 6 8 v10 M190 140 v-12 l5 -8 5 8 v12 M230 140 v-12 l5 -8 5 8 v12 M270 140 v-10 l6 -8 6 8 v10" />
            <rect x="300" y="72" width="26" height="118" />
            <path d="M298 72 L313 38 L328 72 Z" /><rect x="312" y="22" width="2" height="18" />
          </g>
          <circle cx="313" cy="92" r="8" fill="#f4e6b8" /><path d="M313 92 v-5 M313 92 h4" stroke="#2f3d52" stroke-width="1.5" />
          </g>
          <g stroke="#ffffff" stroke-width="1" opacity="0.35"><path d="M20 20 l-6 14 M80 10 l-6 14 M140 30 l-6 14 M200 12 l-6 14 M360 20 l-6 14" /></g>
        }
        @case ('santorini') {
          <g transform="translate(90 0)">
          <path d="M0 120 Q60 110 120 128 L170 190 H0Z" fill="#b89c78" />
          <g fill="#ffffff">
            <rect x="12" y="104" width="22" height="18" /><rect x="38" y="112" width="18" height="16" /><rect x="60" y="118" width="24" height="18" />
            <rect x="24" y="130" width="20" height="16" /><rect x="50" y="138" width="22" height="16" /><rect x="90" y="132" width="18" height="16" />
          </g>
          <g fill="#2f6fb3"><path d="M14 104 a10 10 0 0 1 20 0Z" /><path d="M62 118 a9 9 0 0 1 18 0Z" /><path d="M50 138 a8 8 0 0 1 16 0Z" /></g>
          </g>
          <rect x="120" y="186" width="280" height="4" fill="#ffffff" opacity="0.3" />
        }
        @case ('canal') {
          <g>
            <path d="M40 186 v-56 l14 -14 14 14 v56Z" fill="#b5562f" /><path d="M70 186 v-66 l12 -14 12 14 v66Z" fill="#e2b04a" />
            <path d="M96 186 v-50 l16 -16 16 16 v50Z" fill="#3d5f7f" /><path d="M130 186 v-60 l12 -12 12 12 v60Z" fill="#8a4b3a" />
            <path d="M260 186 v-58 l14 -14 14 14 v58Z" fill="#c76b3b" /><path d="M290 186 v-48 l12 -12 12 12 v48Z" fill="#5b7f5a" />
            <path d="M316 186 v-62 l14 -14 14 14 v62Z" fill="#2f4562" />
          </g>
          <g fill="#ffffff" opacity="0.8"><rect x="50" y="140" width="6" height="8" /><rect x="78" y="134" width="6" height="8" /><rect x="106" y="146" width="6" height="8" /><rect x="270" y="142" width="6" height="8" /><rect x="326" y="138" width="6" height="8" /></g>
          <path d="M170 186 a40 26 0 0 1 80 0" fill="none" stroke="#5a4a3a" stroke-width="5" />
        }
        @case ('mosque') {
          <g fill="#3d2b3f">
            <path d="M150 186 v-40 h100 v40Z" />
            <path d="M160 146 a40 40 0 0 1 80 0Z" /><path d="M140 160 a16 16 0 0 1 32 0Z" /><path d="M228 160 a16 16 0 0 1 32 0Z" />
            <rect x="198" y="96" width="4" height="12" />
            <rect x="122" y="96" width="7" height="90" /><path d="M120 96 L125.5 70 L131 96Z" />
            <rect x="272" y="96" width="7" height="90" /><path d="M270 96 L275.5 70 L281 96Z" />
          </g>
        }
        @case ('fjord') {
          <path d="M0 40 L60 60 L110 120 L150 190 H0Z" fill="#3e5a70" /><path d="M400 30 L330 70 L290 130 L250 190 H400Z" fill="#334d61" />
          <path d="M0 60 L40 70 L70 110 L50 120Z" fill="#4f7a5a" opacity="0.8" /><path d="M400 60 L360 80 L340 120 L380 110Z" fill="#4f7a5a" opacity="0.8" />
          <path d="M60 60 L72 74 L64 76Z M330 70 L320 82 L330 80Z" fill="#ffffff" />
          <path d="M190 182 h30 l-4 6 h-22Z" fill="#c0392b" /><rect x="203" y="168" width="2" height="14" fill="#2a2a2a" />
        }
        @case ('aurora') {
          <g fill="#1e3550"><polygon points="40,192 52,150 64,192" /><polygon points="62,192 72,162 82,192" /><polygon points="320,192 334,144 348,192" /><polygon points="346,192 358,160 370,192" /></g>
          <g fill="#ffffff" opacity="0.9"><polygon points="52,150 47,166 57,166" /><polygon points="334,144 328,162 340,162" /></g>
        }
        @case ('pyramids') {
          <path d="M110 186 L190 90 L270 186Z" fill="#d9a066" /><path d="M190 90 L270 186 L215 186Z" fill="#b8804a" />
          <path d="M240 186 L295 120 L350 186Z" fill="#d9a066" /><path d="M295 120 L350 186 L312 186Z" fill="#b8804a" />
          <path d="M40 186 L80 140 L120 186Z" fill="#cf965c" /><path d="M80 140 L120 186 L94 186Z" fill="#ad7744" />
        }
        @case ('savanna') {
          <circle cx="300" cy="62" r="40" fill="#ffd27a" opacity="0.5" />
          <g fill="#3a2a1c">
            <rect x="96" y="130" width="5" height="58" /><path d="M98 132 l-20 -14 M99 130 l22 -16" stroke="#3a2a1c" stroke-width="3" />
            <ellipse cx="98" cy="114" rx="48" ry="10" /><ellipse cx="118" cy="108" rx="26" ry="7" />
            <rect x="320" y="150" width="4" height="38" /><ellipse cx="322" cy="146" rx="30" ry="7" />
            <path d="M220 188 v-26 l4 -2 v-30 l6 -4 4 4 -4 2 v28 h18 l3 6 v22 h-4 v-16 h-16 v16Z" />
          </g>
        }
        @case ('terraces') {
          <path d="M0 120 Q100 96 200 118 T400 112 V220 H0Z" fill="#7cc48a" />
          <path d="M0 140 Q100 116 200 138 T400 132 V220 H0Z" fill="#62b072" />
          <path d="M0 160 Q100 136 200 158 T400 152 V220 H0Z" fill="#4d9a5f" />
          <path d="M0 178 Q100 156 200 176 T400 170 V220 H0Z" fill="#3f8a52" />
          <path d="M330 176 Q334 146 326 120" stroke="#3b2f2f" stroke-width="3" fill="none" />
          <path d="M326 120 q-18 -4 -28 6 M326 120 q16 -8 28 4 M326 120 q-4 -16 -20 -18" stroke="#2f6d3f" stroke-width="4" fill="none" stroke-linecap="round" />
        }
        @case ('karst') {
          <g fill="#4f7d70">
            <path d="M40 188 Q36 120 60 100 Q84 110 80 188Z" /><path d="M100 188 Q96 140 116 128 Q134 140 130 188Z" fill="#6f978a" />
            <path d="M250 188 Q244 96 276 80 Q304 98 300 188Z" /><path d="M320 188 Q318 130 340 120 Q362 132 356 188Z" fill="#6f978a" />
          </g>
          <path d="M170 184 h44 l-6 6 h-32Z" fill="#5a3a24" /><path d="M186 184 v-30 l18 14 -18 4Z" fill="#c0392b" />
        }
        @case ('burj') {
          <g fill="#4a3a3a">
            <rect x="120" y="150" width="18" height="40" /><rect x="142" y="136" width="14" height="54" /><rect x="300" y="146" width="20" height="44" /><rect x="324" y="132" width="14" height="58" />
            <path d="M232 190 L238 120 L242 120 L244 80 L248 80 L249 40 L251 40 L252 80 L256 80 L258 120 L262 120 L268 190Z" />
            <rect x="249.4" y="14" width="1.2" height="28" />
          </g>
        }
        @case ('skyline') {
          <g fill="#121b36">
            <rect x="60" y="130" width="24" height="60" /><rect x="88" y="110" width="20" height="80" /><rect x="112" y="140" width="26" height="50" />
            <path d="M180 190 v-70 h8 v-14 h6 v-20 h4 v-26 h2 v26 h4 v20 h6 v14 h8 v70Z" />
            <rect x="240" y="120" width="22" height="70" /><rect x="266" y="100" width="18" height="90" /><rect x="288" y="136" width="30" height="54" /><rect x="322" y="116" width="20" height="74" />
          </g>
          <g fill="#ffd98a" opacity="0.7"><rect x="92" y="120" width="3" height="3" /><rect x="100" y="132" width="3" height="3" /><rect x="244" y="130" width="3" height="3" /><rect x="270" y="112" width="3" height="3" /><rect x="326" y="128" width="3" height="3" /><rect x="190" y="130" width="3" height="3" /></g>
        }
        @case ('machupicchu') {
          <path d="M200 190 L250 60 Q262 50 272 64 L320 190Z" fill="#3f6f4a" /><path d="M60 190 L130 110 L200 190Z" fill="#567f5c" />
          <g fill="#b9b2a0"><rect x="100" y="166" width="16" height="10" /><rect x="120" y="160" width="20" height="16" /><rect x="146" y="168" width="14" height="8" /><rect x="164" y="162" width="18" height="14" /></g>
          <g stroke="#6f9a5f" stroke-width="2"><path d="M80 182 h120 M90 176 h100" /></g>
          <path d="M0 80 Q60 70 120 86" stroke="#ffffff" stroke-width="10" opacity="0.35" fill="none" stroke-linecap="round" />
        }
        @case ('glacier') {
          <path d="M60 188 L80 120 L150 108 L240 114 L320 104 L360 124 L380 188Z" fill="#dff1fb" />
          <g stroke="#9fd0ea" stroke-width="3"><path d="M110 120 v66 M150 112 v74 M200 116 v70 M250 112 v74 M300 108 v78 M340 120 v66" /></g>
          <path d="M150 186 l8 -6 8 6Z M260 186 l10 -8 10 8Z" fill="#ffffff" />
        }
      }
      <rect y="186" width="400" height="34" [attr.fill]="p.ground" />
      <rect y="186" width="400" height="3" fill="#ffffff" opacity="0.25" />
    </svg>
  `,
  styles: `
    :host { display: block; overflow: hidden; }
    svg { width: 100%; height: 100%; display: block; }
  `,
})
export class LandscapeComponent {
  @Input() theme = 'mountain';
  /** Identifiant unique du dégradé (plusieurs SVG peuvent coexister sur la page). */
  readonly gid = 'sky-' + Math.random().toString(36).slice(2, 9);

  get p(): Palette {
    return PALETTES[this.theme] ?? PALETTES['mountain'];
  }
}
