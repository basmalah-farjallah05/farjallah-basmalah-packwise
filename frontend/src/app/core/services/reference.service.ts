import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, catchError, map, of, shareReplay } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Activity, Category, Destination, Photo } from '../models';

/** Données de référence, mises en cache (shareReplay) car elles ne changent pas pendant la session. */
@Injectable({ providedIn: 'root' })
export class ReferenceService {
  private http = inject(HttpClient);
  private api = environment.apiUrl;

  readonly destinations$: Observable<Destination[]> = this.http
    .get<Destination[]>(`${this.api}/destinations`)
    .pipe(shareReplay(1));
  readonly activities$: Observable<Activity[]> = this.http
    .get<Activity[]>(`${this.api}/activities`)
    .pipe(shareReplay(1));
  readonly categories$: Observable<Category[]> = this.http
    .get<Category[]>(`${this.api}/categories`)
    .pipe(shareReplay(1));

  /** Une requête par destination au plus : les photos déjà demandées sont gardées en cache. */
  private photos = new Map<number, Observable<Photo | null>>();

  /** Photo de couverture (Wikimedia Commons) ; null si aucune photo (pas d'Internet côté serveur...). */
  photo(destinationId: number): Observable<Photo | null> {
    if (!this.photos.has(destinationId)) {
      this.photos.set(
        destinationId,
        this.http.get<Photo>(`${this.api}/destinations/${destinationId}/photo`, { observe: 'response' }).pipe(
          map((res) => (res.status === 200 ? res.body : null)),
          catchError(() => of(null)),
          shareReplay(1),
        ),
      );
    }
    return this.photos.get(destinationId)!;
  }
}
