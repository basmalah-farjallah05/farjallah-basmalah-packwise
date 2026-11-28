import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { PackingItem } from '../models';
import { PackingStore } from './packing.store';

/** Gestion d'état par Signals : les valeurs calculées se mettent à jour quand la liste change. */
describe('PackingStore', () => {
  let store: PackingStore;
  let http: HttpTestingController;

  const item = (id: number, packed: boolean, weightGrams: number, category = 'Vêtements', owned = true): PackingItem => ({
    id, tripId: 1, name: 'Objet ' + id, category: { id: 1, name: category, icon: '👕' }, quantity: 1, weightGrams,
    packed, owned, source: 'BASE', sourceDetail: null, replacedFrom: null, hasAlternatives: false,
  });

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    store = TestBed.inject(PackingStore);
    http = TestBed.inject(HttpTestingController);
    store.load(1);
    http.expectOne('/api/trips/1').flush({ id: 1, maxWeightKg: 1 });
    http.expectOne('/api/trips/1/items').flush([item(1, true, 300), item(2, false, 400), item(3, false, 500, 'Accessoires', false)]);
  });

  it('calcule progression, poids et alerte de surpoids', () => {
    expect(store.total()).toBe(3);
    expect(store.progress()).toBe(33);
    expect(store.totalWeight()).toBe(1200);
    expect(store.overweight()).toBe(true); // 1,2 kg > 1 kg
    expect(store.missingCount()).toBe(1);
  });

  it('regroupe par catégorie avec le compteur', () => {
    const groups = store.groups();
    expect(groups.map((g) => g.name)).toEqual(['Vêtements', 'Accessoires']);
    expect(groups[0].packed).toBe(1);
    expect(groups[0].items.length).toBe(2);
  });

  it('cocher un objet met à jour immédiatement le pourcentage (mise à jour optimiste)', () => {
    store.togglePacked(store.list()[1]);
    expect(store.progress()).toBe(67);
    http.expectOne((r) => r.url === '/api/items/2/packed').flush(item(2, true, 400));
    http.expectOne('/api/trips/1').flush({ id: 1 });
  });

  it('le filtre « objets manquants » ne garde que les objets non possédés', () => {
    store.missingOnly.set(true);
    expect(store.groups().flatMap((g) => g.items).map((i) => i.id)).toEqual([3]);
  });
});
