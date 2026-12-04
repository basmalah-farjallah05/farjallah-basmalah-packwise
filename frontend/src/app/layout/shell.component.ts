import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/services/auth.service';
import { LogoComponent } from '../shared/components/logo.component';

/**
 * Mise en page des pages privées : barre latérale (menu), barre supérieure (recherche, avatar)
 * et zone de contenu. Sur mobile, la barre latérale devient un menu repliable (US14).
 */
@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, FormsModule, LogoComponent],
  templateUrl: './shell.component.html',
  styleUrl: './shell.component.scss',
})
export class ShellComponent {
  auth = inject(AuthService);
  private router = inject(Router);

  readonly menuOpen = signal(false);
  search = '';

  readonly links = [
    { path: '/accueil', label: 'Accueil', icon: '🏠' },
    { path: '/voyages', label: 'Mes voyages', icon: '🧳' },
    { path: '/valise', label: 'Ma valise intelligente', icon: '🎒' },
    { path: '/profil', label: 'Mon profil', icon: '👤' },
  ];

  /** Recherche globale : ouvre « Mes voyages » filtré sur le texte saisi. */
  onSearch(): void {
    this.router.navigate(['/voyages'], { queryParams: { q: this.search.trim() || null } });
    this.menuOpen.set(false);
  }

  logout(): void {
    this.auth.logout();
  }
}
