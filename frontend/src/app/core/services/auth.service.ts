import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthResponse, LuggageType, TripType, User } from '../models';
import { TripStore } from '../state/trip.store';

const TOKEN_KEY = 'packwise_token';
const USER_KEY = 'packwise_user';

/**
 * Authentification : connexion, inscription, déconnexion et profil.
 * L'utilisateur courant est stocké dans un signal ; le jeton JWT dans le localStorage
 * (ou le sessionStorage si « Se souvenir de moi » n'est pas coché).
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private tripStore = inject(TripStore);
  private api = environment.apiUrl;

  /** Utilisateur connecté (null = visiteur). */
  readonly user = signal<User | null>(this.readUser());
  readonly isLoggedIn = computed(() => this.user() !== null);
  /** Initiales affichées dans l'avatar (« Jihane D. » -> « JD »). */
  readonly initials = computed(() =>
    (this.user()?.name ?? '')
      .split(/\s+/)
      .filter(Boolean)
      .map((p) => p[0].toUpperCase())
      .slice(0, 2)
      .join(''),
  );

  login(email: string, password: string, remember = true): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.api}/auth/login`, { email, password })
      .pipe(tap((res) => this.storeSession(res, remember)));
  }

  register(name: string, email: string, password: string, confirmPassword: string): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.api}/auth/register`, { name, email, password, confirmPassword })
      .pipe(tap((res) => this.storeSession(res, true)));
  }

  updateProfile(data: { name: string; preferredTripTypes: TripType[]; luggageType: LuggageType; language: string }) {
    return this.http.put<User>(`${this.api}/users/me`, data).pipe(tap((user) => this.setUser(user)));
  }

  /** Déconnexion : l'API est sans état, il suffit d'oublier le jeton. */
  logout(): void {
    for (const storage of [localStorage, sessionStorage]) {
      storage.removeItem(TOKEN_KEY);
      storage.removeItem(USER_KEY);
    }
    this.user.set(null);
    this.tripStore.reset();
    this.router.navigate(['/connexion']);
  }

  get token(): string | null {
    return localStorage.getItem(TOKEN_KEY) ?? sessionStorage.getItem(TOKEN_KEY);
  }

  private storeSession(res: AuthResponse, remember: boolean): void {
    const storage = remember ? localStorage : sessionStorage;
    storage.setItem(TOKEN_KEY, res.token);
    storage.setItem(USER_KEY, JSON.stringify(res.user));
    this.user.set(res.user);
  }

  private setUser(user: User): void {
    const storage = localStorage.getItem(TOKEN_KEY) ? localStorage : sessionStorage;
    storage.setItem(USER_KEY, JSON.stringify(user));
    this.user.set(user);
  }

  private readUser(): User | null {
    const raw = localStorage.getItem(USER_KEY) ?? sessionStorage.getItem(USER_KEY);
    return raw ? (JSON.parse(raw) as User) : null;
  }
}
