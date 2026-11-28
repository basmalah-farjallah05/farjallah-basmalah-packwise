import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { TripRequest } from '../models';
import { TripService } from './trip.service';

/** Test du service TripService avec HttpTestingController : on vérifie les requêtes HTTP envoyées. */
// ★ NOTION A9 — Tests unitaires d'un service HTTP
//   HttpTestingController remplace le vrai serveur : on vérifie l'URL et la méthode de chaque requête.
describe('TripService', () => {
  let service: TripService;
  let http: HttpTestingController;

  const request: TripRequest = {
    destinationId: 1,
    startDate: '2027-03-10',
    endDate: '2027-03-19',
    tripTypes: ['AVENTURE', 'CULTURE'],
    luggageType: 'CABINE',
    activityIds: [1, 5],
    draft: false,
  };

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(TripService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify()); // aucune requête inattendue

  it('liste les voyages avec les filtres en paramètres', () => {
    service.list('PLANIFIE', 'japon').subscribe((trips) => expect(trips.length).toBe(0));
    const req = http.expectOne((r) => r.url === '/api/trips');
    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('status')).toBe('PLANIFIE');
    expect(req.request.params.get('q')).toBe('japon');
    req.flush([]);
  });

  it('crée un voyage en POST', () => {
    service.create(request).subscribe((trip) => expect(trip.id).toBe(7));
    const req = http.expectOne('/api/trips');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(request);
    req.flush({ id: 7 });
  });

  it('modifie un voyage en PUT', () => {
    service.update(7, request).subscribe();
    const req = http.expectOne('/api/trips/7');
    expect(req.request.method).toBe('PUT');
    req.flush({ id: 7 });
  });

  it('supprime un voyage en DELETE', () => {
    service.delete(7).subscribe();
    const req = http.expectOne('/api/trips/7');
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });

  it('demande les conseils (Skills + RAG) du voyage', () => {
    service.advice(7).subscribe((a) => expect(a.mode).toBe('LOCAL'));
    http.expectOne('/api/trips/7/advice').flush({ mode: 'LOCAL', tips: [], skills: [], sources: [] });
  });
});
