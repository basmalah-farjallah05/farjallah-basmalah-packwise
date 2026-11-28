import { Component, EventEmitter, Input, Output } from '@angular/core';

/** Boîte de confirmation (suppression d'un voyage ou d'un objet). */
@Component({
  selector: 'app-confirm-dialog',
  template: `
    @if (open) {
      <div class="backdrop" (click)="cancel.emit()">
        <div class="dialog card" role="dialog" aria-modal="true" (click)="$event.stopPropagation()">
          <h3>{{ title }}</h3>
          <p>{{ message }}</p>
          <div class="actions">
            <button type="button" class="btn btn-ghost" (click)="cancel.emit()">Annuler</button>
            <button type="button" class="btn btn-danger" (click)="confirm.emit()">{{ confirmLabel }}</button>
          </div>
        </div>
      </div>
    }
  `,
  styles: `
    .backdrop { position: fixed; inset: 0; background: rgba(15, 29, 58, .45); display: grid; place-items: center; z-index: 50; padding: 16px; }
    .dialog { max-width: 420px; width: 100%; padding: 24px; }
    h3 { margin: 0 0 8px; color: var(--navy); }
    p { color: var(--muted); }
    .actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 16px; }
  `,
})
export class ConfirmDialogComponent {
  @Input() open = false;
  @Input() title = 'Confirmer';
  @Input() message = '';
  @Input() confirmLabel = 'Supprimer';
  @Output() confirm = new EventEmitter<void>();
  @Output() cancel = new EventEmitter<void>();
}
