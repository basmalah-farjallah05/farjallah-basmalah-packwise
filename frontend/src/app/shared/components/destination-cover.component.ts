import { Component, Input, OnChanges, inject, signal } from '@angular/core';
import { Destination, Photo } from '../../core/models';
import { ReferenceService } from '../../core/services/reference.service';
import { LandscapeComponent } from './landscape.component';

/**
 * Image de couverture d'une destination.
 * 1. Affiche tout de suite l'illustration SVG du thème de la destination (aucune dépendance réseau).
 * 2. Demande au backend une photo libre de droits (Wikimedia Commons) ; si elle existe et se charge,
 *    elle apparaît en fondu par-dessus l'illustration, avec ses crédits (auteur, licence).
 * Composant réutilisable : <app-destination-cover [destination]="trip.destination" />
 */
@Component({
  selector: 'app-destination-cover',
  imports: [LandscapeComponent],
  template: `
    <app-landscape [theme]="destination?.imageTheme ?? 'blossom'" />
    @if (photo(); as p) {
      <img [src]="p.url" [alt]="'Photo : ' + destination?.name" loading="lazy" referrerpolicy="no-referrer"
           [class.visible]="loaded()" (load)="loaded.set(true)" (error)="photo.set(null)" />
      @if (loaded() && !compact) {
        <a class="credit" [href]="p.sourcePage" target="_blank" rel="noopener" (click)="$event.stopPropagation()">
          📷 {{ p.author }} · {{ p.license }} · Wikimedia Commons
        </a>
      }
    }
  `,
  styles: `
    :host { display: block; position: relative; overflow: hidden; }
    app-landscape { position: absolute; inset: 0; }
    img { position: absolute; inset: 0; width: 100%; height: 100%; object-fit: cover; opacity: 0; transition: opacity .5s; }
    img.visible { opacity: 1; }
    .credit { position: absolute; left: 8px; bottom: 6px; max-width: calc(100% - 16px); padding: 2px 8px; border-radius: 8px;
      background: rgba(15, 29, 58, .65); color: #fff; font-size: .68rem; text-decoration: none;
      white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
  `,
})
export class DestinationCoverComponent implements OnChanges {
  private refs = inject(ReferenceService);

  @Input() destination: Destination | null = null;
  /** Miniature : pas de crédits superposés (ils restent sur la page de détail). */
  @Input() compact = false;

  readonly photo = signal<Photo | null>(null);
  readonly loaded = signal(false);

  ngOnChanges(): void {
    this.photo.set(null);
    this.loaded.set(false);
    const id = this.destination?.id;
    if (id) this.refs.photo(id).subscribe((p) => { if (this.destination?.id === id) this.photo.set(p); });
  }
}
