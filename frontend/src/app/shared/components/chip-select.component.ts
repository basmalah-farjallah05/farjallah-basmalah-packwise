import { Component, EventEmitter, Input, Output } from '@angular/core';

export interface ChipOption<T> {
  value: T;
  label: string;
  icon?: string;
}

/**
 * Sélecteur à puces (choix simple ou multiple) : types de voyage, activités, préférences.
 * Entrées : options + valeurs sélectionnées ; sortie : nouvelle sélection.
 */
@Component({
  selector: 'app-chip-select',
  template: `
    <div class="chips" role="group">
      @for (opt of options; track opt.value) {
        <button type="button" class="chip" [class.on]="isSelected(opt.value)"
                [attr.aria-pressed]="isSelected(opt.value)" (click)="toggle(opt.value)">
          @if (opt.icon) { <span>{{ opt.icon }}</span> }
          {{ opt.label }}
          @if (multiple && isSelected(opt.value)) { <span class="x">✕</span> }
        </button>
      }
    </div>
  `,
  styles: `
    .chips { display: flex; flex-wrap: wrap; gap: 8px; }
    .chip { display: inline-flex; align-items: center; gap: 6px; border: 1px solid #d9d2c3; background: #fff; color: var(--navy); border-radius: 10px; padding: 7px 12px; font-size: .85rem; cursor: pointer; }
    .chip.on { background: var(--navy); border-color: var(--navy); color: #fff; }
    .x { font-size: .7rem; opacity: .8; }
  `,
})
export class ChipSelectComponent<T> {
  @Input() options: ChipOption<T>[] = [];
  @Input() selected: T[] = [];
  @Input() multiple = false;
  @Output() selectedChange = new EventEmitter<T[]>();

  isSelected(value: T): boolean {
    return this.selected.includes(value);
  }

  toggle(value: T): void {
    let next: T[];
    if (this.multiple) {
      next = this.isSelected(value) ? this.selected.filter((v) => v !== value) : [...this.selected, value];
    } else {
      next = [value];
    }
    this.selectedChange.emit(next);
  }
}
