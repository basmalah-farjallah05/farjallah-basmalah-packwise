import { Component, computed, input } from '@angular/core';
import { RouterLink } from '@angular/router';

/** Page d'erreur claire (404 voyage inexistant, 403 voyage d'un autre utilisateur, URL inconnue). */
@Component({
  selector: 'app-not-found-page',
  imports: [RouterLink],
  template: `
    <div class="wrap">
      <div class="card box">
        <div class="code">{{ code() ?? '404' }}</div>
        <h1>{{ title() }}</h1>
        <p class="muted">{{ message() }}</p>
        <a class="btn btn-primary" routerLink="/accueil">Retour à l'accueil</a>
      </div>
    </div>
  `,
  styles: `
    .wrap { display: grid; place-items: center; min-height: 60vh; padding: 20px; }
    .box { padding: 40px; text-align: center; max-width: 460px; }
    .code { font-size: 4rem; font-weight: 800; color: var(--gold); }
    h1 { margin: 0 0 8px; }
  `,
})
export class NotFoundPage {
  code = input<string>();
  readonly title = computed(() => (this.code() === '403' ? 'Accès refusé' : 'Page introuvable'));
  readonly message = computed(() =>
    this.code() === '403'
      ? "Ce voyage appartient à un autre utilisateur : vous ne pouvez pas le consulter."
      : "Le voyage ou la page demandée n'existe pas (ou a été supprimé).",
  );
}
