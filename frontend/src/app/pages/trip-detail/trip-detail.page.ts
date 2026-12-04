import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, input, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { Advice, CLIMATE_CONDITION_LABELS, Trip, tripTypesLabel } from '../../core/models';
import { NotificationService } from '../../core/services/notification.service';
import { TripService } from '../../core/services/trip.service';
import { TripStore } from '../../core/state/trip.store';
import { ConfirmDialogComponent } from '../../shared/components/confirm-dialog.component';
import { ClimateChartComponent, monthsBetween } from '../../shared/components/climate-chart.component';
import { DestinationCoverComponent } from '../../shared/components/destination-cover.component';
import { TripStatusPipe } from '../../shared/pipes/trip-status.pipe';
import { WeightPipe } from '../../shared/pipes/weight.pipe';

/** Détails d'un voyage (US06, US07, US13) : résumé, activités, conseils (Skills + RAG), suppression. */
@Component({
  selector: 'app-trip-detail-page',
  imports: [DatePipe, DecimalPipe, RouterLink, DestinationCoverComponent, ClimateChartComponent, ConfirmDialogComponent, TripStatusPipe, WeightPipe],
  templateUrl: './trip-detail.page.html',
  styleUrl: './trip-detail.page.scss',
})
export class TripDetailPage implements OnInit {
  private api = inject(TripService);
  private store = inject(TripStore);
  private notify = inject(NotificationService);
  private router = inject(Router);

  /** Paramètre de route :id. */
  // ★ NOTION A5 — Paramètre de route reçu comme input
  //   Grâce à withComponentInputBinding() (app.config.ts), le :id de l'URL arrive directement ici.
  id = input.required<string>();

  readonly trip = signal<Trip | null>(null);
  readonly advice = signal<Advice | null>(null);
  readonly tab = signal<'checklist' | 'activites' | 'infos'>('checklist');
  readonly confirmDelete = signal(false);
  readonly generating = signal(false);
  readonly conditionLabels = CLIMATE_CONDITION_LABELS;

  ngOnInit(): void {
    // Les erreurs (403/404) sont déjà traitées par l'errorInterceptor (redirection vers la page d'erreur)
    this.api.get(+this.id()).subscribe({ next: (trip) => this.trip.set(trip), error: () => {} });
    this.api.advice(+this.id()).subscribe({ next: (advice) => this.advice.set(advice), error: () => {} });
  }

  typesLabel(trip: Trip): string {
    return tripTypesLabel(trip.tripTypes);
  }

  tripMonths(trip: Trip): number[] {
    return monthsBetween(trip.startDate, trip.endDate);
  }

  activityNames(trip: Trip): string {
    return trip.activities.map((a) => a.name).join(', ');
  }

  generate(): void {
    this.generating.set(true);
    this.api.generate(+this.id()).subscribe({
      next: (trip) => {
        this.store.upsert(trip);
        this.notify.success('Valise générée !');
        this.router.navigate(['/voyages', trip.id, 'valise']);
      },
      error: () => this.generating.set(false),
    });
  }

  remove(): void {
    this.store.delete(+this.id()).subscribe(() => {
      this.notify.success('Voyage supprimé.');
      this.router.navigate(['/voyages']);
    });
  }
}
