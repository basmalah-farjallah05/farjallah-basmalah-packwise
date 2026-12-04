import { DatePipe } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Trip, tripTypesLabel } from '../../core/models';
import { TripStatusPipe } from '../pipes/trip-status.pipe';
import { DestinationCoverComponent } from './destination-cover.component';

/**
 * Carte d'un voyage, réutilisée par le tableau de bord (mode "large") et la liste (mode "row").
 * Communication parent <- enfant via @Output : le parent décide quoi faire au clic.
 */
@Component({
  selector: 'app-trip-card',
  imports: [DatePipe, TripStatusPipe, DestinationCoverComponent],
  template: `
    <article class="trip" [class.row]="layout === 'row'" (click)="open.emit(trip)">
      <app-destination-cover class="thumb" [destination]="trip.destination" [compact]="true" />
      <div class="body">
        <h3>{{ trip.destination.flag }} {{ trip.title }}</h3>
        @if (layout === 'large') {
          <p class="meta">📅 {{ trip.startDate | date: 'd MMM' }} – {{ trip.endDate | date: 'd MMM y' }}</p>
          <p class="meta">🧭 {{ typeLabel }} • {{ activityNames }}</p>
          <div class="progress-line">
            <div class="bar"><span [style.width.%]="trip.progress"></span></div>
            <strong>{{ trip.progress }}%</strong>
            @if (trip.status === 'BROUILLON') {
              <button type="button" class="btn btn-ghost btn-sm" (click)="$event.stopPropagation(); open.emit(trip)">Brouillon · compléter →</button>
            } @else {
              <button type="button" class="btn btn-gold btn-sm" (click)="$event.stopPropagation(); openPacking.emit(trip)">
                Voir la valise →
              </button>
            }
          </div>
        } @else {
          <p class="meta">{{ trip.durationDays }} jours • {{ typeLabel }} • {{ trip.startDate | date: 'd MMM y' }}</p>
        }
      </div>
      @if (layout === 'row') {
        <span class="badge" [class]="'status-' + trip.status">{{ trip.status | tripStatus }}</span>
        <span class="chevron" aria-hidden="true">→</span>
      }
    </article>
  `,
  styles: `
    .trip { display: grid; grid-template-columns: 160px 1fr; gap: 16px; background: #fff; border-radius: var(--radius); padding: 12px; box-shadow: var(--shadow); cursor: pointer; transition: transform .15s; }
    .trip:hover { transform: translateY(-2px); }
    .thumb { height: 110px; border-radius: 12px; }
    h3 { margin: 4px 0 8px; font-size: 1.05rem; color: var(--navy); }
    .meta { margin: 4px 0; color: var(--muted); font-size: .85rem; }
    .progress-line { display: flex; align-items: center; gap: 12px; margin-top: 10px; flex-wrap: wrap; }
    .bar { flex: 1; min-width: 80px; height: 8px; border-radius: 8px; background: #ece6d8; overflow: hidden; }
    .bar span { display: block; height: 100%; background: var(--navy); border-radius: 8px; }
    .trip.row { grid-template-columns: 96px 1fr auto auto; align-items: center; }
    .trip.row .thumb { height: 64px; }
    .chevron { font-size: 1.2rem; color: var(--navy); padding: 0 6px; }
    @media (max-width: 600px) {
      .trip { grid-template-columns: 1fr; }
      .trip.row { grid-template-columns: 72px 1fr; }
      .trip.row .badge { grid-column: 2; justify-self: start; }
      .chevron { display: none; }
    }
  `,
})
export class TripCardComponent {
  @Input({ required: true }) trip!: Trip;
  @Input() layout: 'large' | 'row' = 'row';
  @Output() open = new EventEmitter<Trip>();
  @Output() openPacking = new EventEmitter<Trip>();

  get typeLabel(): string {
    return tripTypesLabel(this.trip.tripTypes);
  }

  get activityNames(): string {
    return this.trip.activities.map((a) => a.name).join(', ');
  }
}
