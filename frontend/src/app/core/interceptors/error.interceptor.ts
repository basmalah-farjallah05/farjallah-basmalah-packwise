import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { NotificationService } from '../services/notification.service';

/**
 * Gestion centralisée des erreurs HTTP :
 *  401 -> session expirée, déconnexion ; 403 / 404 -> message + page d'erreur ;
 *  0 / 5xx -> message générique. Les erreurs 400/409 sont laissées aux formulaires
 *  qui affichent le message précis sous les champs concernés.
 */
// ★ NOTION A11 — Bonus : Interceptor (erreurs centralisées)
//   Un seul endroit pour traiter 401, 403, 404 et 500 au lieu de répéter le code dans chaque page.
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const notify = inject(NotificationService);
  const auth = inject(AuthService);
  const router = inject(Router);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      const message: string | undefined = error.error?.message;
      const isLogin = req.url.endsWith('/auth/login');
      switch (error.status) {
        case 0:
          notify.error("Impossible de joindre le serveur. Vérifiez que l'API est démarrée.");
          break;
        case 401:
          if (!isLogin) {
            notify.error('Votre session a expiré, veuillez vous reconnecter.');
            auth.logout();
          }
          break;
        case 403:
          notify.error(message ?? 'Accès refusé.');
          router.navigate(['/erreur'], { queryParams: { code: 403 } });
          break;
        case 404:
          if (req.method === 'GET') router.navigate(['/erreur'], { queryParams: { code: 404 } });
          else notify.error(message ?? 'Ressource introuvable.');
          break;
        default:
          if (error.status >= 500) notify.error('Erreur du serveur, réessayez plus tard.');
      }
      return throwError(() => error);
    }),
  );
};
