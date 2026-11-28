import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Alternative, ItemRequest, PackingItem } from '../models';

/** Accès HTTP aux objets de la valise (CRUD complet) et à leurs alternatives. */
@Injectable({ providedIn: 'root' })
export class ItemService {
  private http = inject(HttpClient);
  private api = environment.apiUrl;

  list(tripId: number, missingOnly = false): Observable<PackingItem[]> {
    const params = missingOnly ? new HttpParams().set('missing', true) : undefined;
    return this.http.get<PackingItem[]>(`${this.api}/trips/${tripId}/items`, { params });
  }

  get(id: number): Observable<PackingItem> {
    return this.http.get<PackingItem>(`${this.api}/items/${id}`);
  }

  create(tripId: number, item: ItemRequest): Observable<PackingItem> {
    return this.http.post<PackingItem>(`${this.api}/trips/${tripId}/items`, item);
  }

  update(id: number, item: ItemRequest): Observable<PackingItem> {
    return this.http.put<PackingItem>(`${this.api}/items/${id}`, item);
  }

  setPacked(id: number, value: boolean): Observable<PackingItem> {
    return this.http.patch<PackingItem>(`${this.api}/items/${id}/packed`, null, { params: { value } });
  }

  setOwned(id: number, value: boolean): Observable<PackingItem> {
    return this.http.patch<PackingItem>(`${this.api}/items/${id}/owned`, null, { params: { value } });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.api}/items/${id}`);
  }

  alternatives(id: number): Observable<Alternative[]> {
    return this.http.get<Alternative[]>(`${this.api}/items/${id}/alternatives`);
  }

  chooseAlternative(id: number, alternativeId: number): Observable<PackingItem> {
    return this.http.post<PackingItem>(`${this.api}/items/${id}/alternatives/${alternativeId}`, {});
  }
}
