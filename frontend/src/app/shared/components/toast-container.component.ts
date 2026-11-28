import { Component, inject } from '@angular/core';
import { NotificationService } from '../../core/services/notification.service';

/** Affiche les notifications (signal du NotificationService). */
@Component({
  selector: 'app-toast-container',
  template: `
    <div class="toasts" aria-live="polite">
      @for (t of notifications.toasts(); track t.id) {
        <div class="toast" [class]="t.type" (click)="notifications.dismiss(t.id)">{{ t.message }}</div>
      }
    </div>
  `,
  styles: `
    .toasts { position: fixed; bottom: 20px; right: 20px; display: flex; flex-direction: column; gap: 8px; z-index: 100; max-width: 360px; }
    .toast { padding: 12px 16px; border-radius: 12px; color: #fff; background: var(--navy); box-shadow: var(--shadow); cursor: pointer; font-size: .9rem; }
    .toast.success { background: #1f7a52; }
    .toast.error { background: #b23b30; }
  `,
})
export class ToastContainerComponent {
  notifications = inject(NotificationService);
}
