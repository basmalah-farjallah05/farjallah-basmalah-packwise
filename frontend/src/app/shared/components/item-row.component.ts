import { Component, EventEmitter, Input, Output } from '@angular/core';
import { PackingItem } from '../../core/models';
import { WeightPipe } from '../pipes/weight.pipe';

/**
 * Ligne d'un objet de la valise : case à cocher, nom, quantité, poids et actions.
 * Le composant n'appelle pas l'API : il émet des événements (@Output) que la page traite.
 */
@Component({
  selector: 'app-item-row',
  imports: [WeightPipe],
  template: `
    <!-- ★ NOTION A2 — Directives : @if / @for / [class.x]
         [class.missing] ajoute la classe CSS si la condition est vraie ;
         @if affiche un bloc selon une condition (nouvelle syntaxe de contrôle Angular).
    -->
    <div class="row" [class.missing]="!item.owned" [class.packed]="item.packed">
      <button type="button" class="check" [disabled]="!item.owned" (click)="toggle.emit(item)"
              [attr.aria-label]="(item.packed ? 'Décocher ' : 'Cocher ') + item.name" [attr.aria-pressed]="item.packed">
        @if (item.packed) { ✓ }
      </button>
      <div class="info">
        <span class="name">{{ item.name }}@if (item.quantity > 1) { <em> × {{ item.quantity }}</em> }</span>
        <span class="sub">
          {{ item.weightGrams * item.quantity | weight }}
          @if (item.replacedFrom) { · remplace « {{ item.replacedFrom }} » }
          @if (!item.owned) { · <strong class="warn">Je ne l'ai pas</strong> }
          <span class="src" [title]="item.sourceDetail ?? ''">{{ sourceLabel }}</span>
        </span>
      </div>
      <div class="actions">
        @if (item.owned) {
          <button type="button" class="link" (click)="ownedChange.emit(false)" title="Signaler que je ne possède pas cet objet">Je ne l'ai pas</button>
        } @else {
          @if (item.hasAlternatives) {
            <button type="button" class="link gold" (click)="alternatives.emit(item)">Alternatives</button>
          }
          <button type="button" class="link" (click)="ownedChange.emit(true)">Je l'ai</button>
        }
        <button type="button" class="icon" (click)="edit.emit(item)" title="Modifier" aria-label="Modifier">✎</button>
        <button type="button" class="icon" (click)="remove.emit(item)" title="Supprimer" aria-label="Supprimer">🗑</button>
      </div>
    </div>
  `,
  styles: `
    .row { display: flex; align-items: center; gap: 12px; padding: 8px 4px; border-bottom: 1px solid #f1ece0; }
    .row:last-child { border-bottom: 0; }
    .check { width: 24px; height: 24px; flex: none; border-radius: 50%; border: 2px solid #c9c2b3; background: #fff; color: #fff; font-weight: 700; cursor: pointer; display: grid; place-items: center; padding: 0; }
    .packed .check { background: var(--green); border-color: var(--green); }
    .check:disabled { opacity: .4; cursor: not-allowed; }
    .info { flex: 1; display: flex; flex-direction: column; min-width: 0; }
    .name { color: var(--navy); }
    .packed .name { color: var(--muted); }
    .missing .name { color: var(--red); }
    .sub { font-size: .78rem; color: var(--muted); }
    .warn { color: var(--red); }
    .src { margin-left: 6px; padding: 1px 6px; border-radius: 6px; background: #f3efe5; font-size: .7rem; }
    .actions { display: flex; gap: 4px; align-items: center; flex-wrap: wrap; justify-content: flex-end; }
    .link { background: none; border: 0; color: var(--navy); font-size: .78rem; cursor: pointer; text-decoration: underline; }
    .link.gold { color: #a7731b; font-weight: 600; }
    .icon { background: none; border: 0; cursor: pointer; font-size: .95rem; padding: 4px; opacity: .65; }
    .icon:hover { opacity: 1; }
  `,
})
export class ItemRowComponent {
  // ★ NOTION A1 — Composant réutilisable : @Input / @Output
  //   Le parent DONNE l'objet à afficher par @Input ([item]="...") ;
  //   le composant RENVOIE les actions par @Output (toggle, remove...) sans appeler l'API lui-même.
  @Input({ required: true }) item!: PackingItem;
  @Output() toggle = new EventEmitter<PackingItem>();
  @Output() ownedChange = new EventEmitter<boolean>();
  @Output() alternatives = new EventEmitter<PackingItem>();
  @Output() edit = new EventEmitter<PackingItem>();
  @Output() remove = new EventEmitter<PackingItem>();

  /** Origine de l'objet : règle de base, Agent Skill, base documentaire (RAG) ou ajout manuel. */
  get sourceLabel(): string {
    switch (this.item.source) {
      case 'SKILL': return 'Skill';
      case 'RAG': return 'RAG';
      case 'BASE': return 'Base';
      default: return 'Ajout manuel';
    }
  }
}
