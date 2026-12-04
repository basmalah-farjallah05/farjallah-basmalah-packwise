import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Advice, Dashboard, Trip, TripRequest, TripStatus } from '../models';

/** Accès HTTP aux voyages (CRUD complet), au tableau de bord et aux conseils. */
// ★ NOTION A4 — Service et injection de dépendances
//   @Injectable({ providedIn: 'root' }) : une seule instance partagée par toute l'application ;
//   inject(HttpClient) : Angular fournit lui-même la dépendance (injection de dépendances).
@Injectable({ providedIn: 'root' })
export class TripService {
  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/trips`;

  // ★ NOTION A7 — HttpClient : CRUD complet
  //   GET (list, get), POST (create), PUT (update), DELETE (delete) : les 4 opérations du CRUD.
  //   Chaque méthode renvoie un Observable : la requête part quand le composant fait subscribe().
  list(status?: TripStatus | null, q?: string | null): Observable<Trip[]> {
    let params = new HttpParams();
    if (status) params = params.set('status', status);
    if (q) params = params.set('q', q);
    return this.http.get<Trip[]>(this.url, { params });
  }

  get(id: number): Observable<Trip> {
    return this.http.get<Trip>(`${this.url}/${id}`);
  }

  create(trip: TripRequest): Observable<Trip> {
    return this.http.post<Trip>(this.url, trip);
  }

  update(id: number, trip: TripRequest): Observable<Trip> {
    return this.http.put<Trip>(`${this.url}/${id}`, trip);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  generate(id: number): Observable<Trip> {
    return this.http.post<Trip>(`${this.url}/${id}/generate`, {});
  }

  advice(id: number): Observable<Advice> {
    return this.http.get<Advice>(`${this.url}/${id}/advice`);
  }

  dashboard(): Observable<Dashboard> {
    return this.http.get<Dashboard>(`${environment.apiUrl}/dashboard`);
  }
}
