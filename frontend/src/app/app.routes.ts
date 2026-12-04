import { Routes } from '@angular/router';
import { authGuard, guestGuard } from './core/guards/auth.guard';
import { ShellComponent } from './layout/shell.component';

/**
 * Routes de l'application. Les pages sont chargées à la demande (loadComponent).
 * Toutes les pages privées sont regroupées sous le ShellComponent, protégé par authGuard.
 */
export const routes: Routes = [
  {
    path: 'connexion',
    canActivate: [guestGuard],
    loadComponent: () => import('./pages/auth/auth.page').then((m) => m.AuthPage),
    title: 'Connexion – PackWise',
  },
  {
    path: '',
    component: ShellComponent,
    canActivate: [authGuard],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'accueil' },
      { path: 'accueil', loadComponent: () => import('./pages/dashboard/dashboard.page').then((m) => m.DashboardPage), title: 'Accueil – PackWise' },
      { path: 'voyages', loadComponent: () => import('./pages/trips/trips.page').then((m) => m.TripsPage), title: 'Mes voyages – PackWise' },
      { path: 'voyages/nouveau', loadComponent: () => import('./pages/trip-form/trip-form.page').then((m) => m.TripFormPage), title: 'Créer un voyage – PackWise' },
      // ★ NOTION A5 — Routage avec paramètres et chargement paresseux
      //   :id est un paramètre de route ; loadComponent charge la page seulement quand on y va (lazy loading).
      { path: 'voyages/:id', loadComponent: () => import('./pages/trip-detail/trip-detail.page').then((m) => m.TripDetailPage), title: 'Détails du voyage – PackWise' },
      { path: 'voyages/:id/modifier', loadComponent: () => import('./pages/trip-form/trip-form.page').then((m) => m.TripFormPage), title: 'Modifier le voyage – PackWise' },
      { path: 'voyages/:id/valise', loadComponent: () => import('./pages/packing/packing.page').then((m) => m.PackingPage), title: 'Ma valise – PackWise' },
      { path: 'voyages/:id/objets/:itemId/alternatives', loadComponent: () => import('./pages/alternatives/alternatives.page').then((m) => m.AlternativesPage), title: 'Alternatives – PackWise' },
      { path: 'valise', loadComponent: () => import('./pages/packing-home/packing-home.page').then((m) => m.PackingHomePage), title: 'Ma valise intelligente – PackWise' },
      { path: 'profil', loadComponent: () => import('./pages/profile/profile.page').then((m) => m.ProfilePage), title: 'Mon profil – PackWise' },
      { path: 'erreur', loadComponent: () => import('./pages/not-found/not-found.page').then((m) => m.NotFoundPage), title: 'Erreur – PackWise' },
    ],
  },
  { path: '**', loadComponent: () => import('./pages/not-found/not-found.page').then((m) => m.NotFoundPage), title: 'Page introuvable – PackWise' },
];
