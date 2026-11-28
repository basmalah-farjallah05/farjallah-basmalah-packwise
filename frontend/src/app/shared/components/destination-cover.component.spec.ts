import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { Destination, Photo } from '../../core/models';
import { ReferenceService } from '../../core/services/reference.service';
import { DestinationCoverComponent } from './destination-cover.component';

describe('DestinationCoverComponent', () => {
  const dest = { id: 7, name: 'Paris', imageTheme: 'paris' } as Destination;

  function create(photo: Photo | null) {
    TestBed.configureTestingModule({
      providers: [{ provide: ReferenceService, useValue: { photo: () => of(photo) } }],
    });
    const fixture = TestBed.createComponent(DestinationCoverComponent);
    fixture.componentInstance.destination = dest;
    fixture.componentInstance.ngOnChanges();
    fixture.detectChanges();
    return fixture;
  }

  it("affiche l'illustration quand aucune photo n'est disponible", () => {
    const el: HTMLElement = create(null).nativeElement;
    expect(el.querySelector('app-landscape')).toBeTruthy();
    expect(el.querySelector('img')).toBeNull();
  });

  it('superpose la photo et ses crédits une fois chargée', () => {
    const fixture = create({ url: 'https://upload.wikimedia.org/x.jpg', author: 'Jane Doe', license: 'CC BY-SA 4.0', sourcePage: 'https://commons.wikimedia.org/wiki/File:X.jpg' });
    const img: HTMLImageElement = fixture.nativeElement.querySelector('img');
    expect(img.src).toContain('upload.wikimedia.org');
    img.dispatchEvent(new Event('load'));
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('.credit').textContent).toContain('Jane Doe · CC BY-SA 4.0');
  });
});
