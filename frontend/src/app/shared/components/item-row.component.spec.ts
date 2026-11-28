import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PackingItem } from '../../core/models';
import { ItemRowComponent } from './item-row.component';

/** Test du composant ItemRow : affichage (@Input) et événements émis (@Output). */
describe('ItemRowComponent', () => {
  let fixture: ComponentFixture<ItemRowComponent>;
  let component: ItemRowComponent;

  const item: PackingItem = {
    id: 3, tripId: 1, name: 'Lampe frontale', category: { id: 8, name: 'Équipement', icon: '🎒' },
    quantity: 2, weightGrams: 90, packed: false, owned: true, source: 'SKILL',
    sourceDetail: 'skill randonnee', replacedFrom: null, hasAlternatives: true,
  };

  function render(value: PackingItem) {
    fixture.componentRef.setInput('item', value);
    fixture.detectChanges();
  }

  beforeEach(() => {
    fixture = TestBed.createComponent(ItemRowComponent);
    component = fixture.componentInstance;
  });

  it('affiche le nom, la quantité, le poids total et l’origine', () => {
    render(item);
    const text = fixture.nativeElement.textContent;
    expect(text).toContain('Lampe frontale');
    expect(text).toContain('× 2');
    expect(text).toContain('180 g');
    expect(text).toContain('Skill');
  });

  it('émet "toggle" quand on coche l’objet', () => {
    render(item);
    let emitted: PackingItem | undefined;
    component.toggle.subscribe((i) => (emitted = i));
    fixture.nativeElement.querySelector('button.check').click();
    expect(emitted?.id).toBe(3);
  });

  it('émet ownedChange(false) sur « Je ne l’ai pas »', () => {
    render(item);
    let owned: boolean | undefined;
    component.ownedChange.subscribe((v) => (owned = v));
    const button = [...fixture.nativeElement.querySelectorAll('button.link')].find((b: HTMLElement) => b.textContent?.includes("Je ne l'ai pas")) as HTMLButtonElement;
    button.click();
    expect(owned).toBe(false);
  });

  it('propose les alternatives pour un objet manquant et désactive la case', () => {
    render({ ...item, owned: false });
    const el: HTMLElement = fixture.nativeElement;
    expect(el.textContent).toContain('Alternatives');
    expect((el.querySelector('button.check') as HTMLButtonElement).disabled).toBe(true);
  });
});
