import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';

/** Ajoute l'en-tête « Authorization: Bearer <jeton> » à chaque requête vers l'API. */
// ★ NOTION A11 — Bonus : Interceptor (jeton JWT)
//   Intercepte TOUTES les requêtes HTTP et ajoute le jeton : aucun service n'a besoin de le faire.
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const token = inject(AuthService).token;
  if (!token || !req.url.startsWith('/api')) return next(req);
  return next(req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }));
};
