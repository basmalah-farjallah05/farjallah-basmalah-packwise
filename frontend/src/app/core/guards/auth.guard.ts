import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

/** Protège les pages privées : un visiteur est renvoyé vers la connexion. */
// ★ NOTION A10 — Bonus : Guard (protection des routes)
//   Exécuté AVANT d'ouvrir une page privée : sans jeton, redirection vers /connexion.
export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  if (auth.isLoggedIn() && auth.token) return true;
  return inject(Router).createUrlTree(['/connexion'], { queryParams: { retour: state.url } });
};

/** Empêche un utilisateur déjà connecté de revenir sur la page de connexion. */
export const guestGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.isLoggedIn() && auth.token ? inject(Router).createUrlTree(['/accueil']) : true;
};
