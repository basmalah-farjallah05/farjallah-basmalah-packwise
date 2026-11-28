import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { AbstractControl, FormControl, FormGroup, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { Destination, LuggageType, TRIP_TYPE_OPTIONS, Trip, TripRequest, TripType, tripTypesLabel } from '../../core/models';
import { AuthService } from '../../core/services/auth.service';
import { NotificationService } from '../../core/services/notification.service';
import { ReferenceService } from '../../core/services/reference.service';
import { TripService } from '../../core/services/trip.service';
import { TripStore } from '../../core/state/trip.store';
import { ChipOption, ChipSelectComponent } from '../../shared/components/chip-select.component';
import { DestinationCoverComponent } from '../../shared/components/destination-cover.component';
import { dateRangeValidator } from '../../shared/validators/date-range.validator';

/** Au moins un élément dans un tableau (activités). */
function notEmpty(control: AbstractControl): ValidationErrors | null {
  return Array.isArray(control.value) && control.value.length > 0 ? null : { required: true };
}

/**
 * Assistant « Créer un voyage » en 4 étapes (US02), réutilisé pour la modification (US07).
 * Chaque étape est un FormGroup validé avant de passer à la suivante.
 */
@Component({
  selector: 'app-trip-form-page',
  imports: [ReactiveFormsModule, ChipSelectComponent, DestinationCoverComponent],
  templateUrl: './trip-form.page.html',
  styleUrl: './trip-form.page.scss',
})
export class TripFormPage implements OnInit {
  private refs = inject(ReferenceService);
  private tripApi = inject(TripService);
  private store = inject(TripStore);
  private auth = inject(AuthService);
  private notify = inject(NotificationService);
  private router = inject(Router);

  /** Paramètre de route :id (présent seulement en modification). */
  id = input<string>();
  readonly isEdit = computed(() => !!this.id());

  readonly destinations = toSignal(this.refs.destinations$, { initialValue: [] });
  readonly activities = toSignal(this.refs.activities$, { initialValue: [] });
  readonly activityOptions = computed<ChipOption<number>[]>(() =>
    this.activities().map((a) => ({ value: a.id, label: a.name, icon: a.icon })),
  );
  readonly typeOptions: ChipOption<TripType>[] = TRIP_TYPE_OPTIONS;
  /** Destinations regroupées par pays pour la liste déroulante (balises <optgroup>). */
  readonly destinationGroups = computed(() => {
    const groups = new Map<string, Destination[]>();
    for (const d of this.destinations()) {
      if (!groups.has(d.country)) groups.set(d.country, []);
      groups.get(d.country)!.push(d);
    }
    return [...groups.entries()]
      .sort(([a], [b]) => a.localeCompare(b, 'fr'))
      .map(([country, list]) => ({ country, list: list.sort((a, b) => a.name.localeCompare(b.name, 'fr')) }));
  });
  readonly steps = ['Destination', 'Activités', 'Options', 'Résultat'];
  readonly step = signal(0);
  readonly saving = signal(false);
  readonly serverError = signal<string | null>(null);
  /** Le voyage modifié est-il un brouillon ? (on peut alors le laisser en brouillon ou le planifier) */
  readonly editingDraft = signal(false);

  // ★ NOTION A6 — Formulaire réactif (un FormGroup par étape)
  //   Le formulaire est décrit dans le code TypeScript : chaque FormControl a sa valeur et ses validateurs ;
  //   le template s'y relie avec [formGroup] et formControlName.
  readonly form = new FormGroup({
    destination: new FormGroup(
      {
        destinationId: new FormControl<number | null>(null, Validators.required),
        city: new FormControl('', { nonNullable: true, validators: Validators.maxLength(80) }),
        startDate: new FormControl('', { nonNullable: true, validators: Validators.required }),
        endDate: new FormControl('', { nonNullable: true, validators: Validators.required }),
      },
      { validators: dateRangeValidator('startDate', 'endDate') },
    ),
    activities: new FormGroup({
      tripTypes: new FormControl<TripType[]>(['AVENTURE'], { nonNullable: true, validators: notEmpty }),
      activityIds: new FormControl<number[]>([], { nonNullable: true, validators: notEmpty }),
    }),
    options: new FormGroup({
      luggageType: new FormControl<LuggageType>('CABINE', { nonNullable: true }),
      maxWeightKg: new FormControl<number>(10, { nonNullable: true, validators: [Validators.required, Validators.min(1), Validators.max(50)] }),
      title: new FormControl('', { nonNullable: true, validators: Validators.maxLength(120) }),
      notes: new FormControl('', { nonNullable: true, validators: Validators.maxLength(500) }),
    }),
  });

  /** Valeurs du formulaire sous forme de signal (pour l'aperçu et l'illustration). */
  private readonly value = toSignal(this.form.valueChanges, { initialValue: this.form.getRawValue() });

  readonly selectedDestination = computed(() =>
    this.destinations().find((d) => d.id === this.value().destination?.destinationId) ?? null,
  );
  readonly duration = computed(() => {
    const { startDate, endDate } = this.value().destination ?? {};
    if (!startDate || !endDate || endDate < startDate) return null;
    return Math.round((Date.parse(endDate) - Date.parse(startDate)) / 86_400_000) + 1;
  });
  /**
   * Aperçu du climat à partir des normales mensuelles de la destination (pondérées jour par jour).
   * Le backend affine ensuite avec les données réelles Open-Meteo lorsqu'il a accès à Internet.
   */
  readonly climatePreview = computed(() => {
    const d = this.selectedDestination();
    const { startDate, endDate } = this.value().destination ?? {};
    if (!d || !startDate || !endDate || endDate < startDate) return null;
    let high = 0, low = 0, rain = 0, days = 0;
    for (let t = Date.parse(startDate); t <= Date.parse(endDate) && days < 366; t += 86_400_000, days++) {
      const date = new Date(t);
      const m = date.getUTCMonth();
      const monthLength = new Date(Date.UTC(date.getUTCFullYear(), m + 1, 0)).getUTCDate();
      high += d.climateHigh[m];
      low += d.climateLow[m];
      rain += d.climateRainDays[m] / monthLength;
    }
    return { high: Math.round(high / days), low: Math.round(low / days), rain: Math.round(rain) };
  });
  readonly selectedActivityNames = computed(() =>
    this.activities().filter((a) => this.value().activities?.activityIds?.includes(a.id)).map((a) => a.name),
  );
  readonly typeLabel = computed(() => tripTypesLabel(this.value().activities?.tripTypes ?? []));

  ngOnInit(): void {
    const id = this.id();
    if (id) {
      this.tripApi.get(+id).subscribe((trip) => this.fill(trip));
    } else {
      // Les préférences du profil pré-remplissent l'assistant (US12)
      const user = this.auth.user();
      if (user) {
        this.setLuggage(user.luggageType);
        if (user.preferredTripTypes.length) this.form.controls.activities.controls.tripTypes.setValue([...user.preferredTripTypes]);
      }
    }
  }

  get destinationGroup() {
    return this.form.controls.destination;
  }
  get activitiesGroup() {
    return this.form.controls.activities;
  }
  get optionsGroup() {
    return this.form.controls.options;
  }

  /** Groupe de l'étape courante (les étapes 1 à 3 ont chacune leur FormGroup). */
  private currentGroup(): FormGroup | null {
    return [this.destinationGroup, this.activitiesGroup, this.optionsGroup][this.step()] ?? null;
  }

  next(): void {
    const group = this.currentGroup();
    if (group && group.invalid) {
      group.markAllAsTouched();
      return;
    }
    this.step.update((s) => Math.min(s + 1, 3));
  }

  previous(): void {
    if (this.step() === 0) {
      this.router.navigate(this.isEdit() ? ['/voyages', this.id()] : ['/voyages']);
    } else {
      this.step.update((s) => s - 1);
    }
  }

  /** On ne peut cliquer sur une étape suivante que si les précédentes sont valides. */
  goTo(index: number): void {
    const groups = [this.destinationGroup, this.activitiesGroup, this.optionsGroup];
    for (let i = 0; i < index; i++) {
      if (groups[i].invalid) {
        groups[i].markAllAsTouched();
        this.step.set(i);
        return;
      }
    }
    this.step.set(index);
  }

  setLuggage(type: LuggageType): void {
    this.optionsGroup.controls.luggageType.setValue(type);
    this.optionsGroup.controls.maxWeightKg.setValue(type === 'CABINE' ? 10 : 23);
  }

  show(control: AbstractControl): boolean {
    return control.invalid && control.touched;
  }

  submit(draft: boolean): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.goTo(3);
      return;
    }
    const v = this.form.getRawValue();
    const request: TripRequest = {
      title: v.options.title || null,
      destinationId: v.destination.destinationId!,
      city: v.destination.city || null,
      startDate: v.destination.startDate,
      endDate: v.destination.endDate,
      tripTypes: v.activities.tripTypes,
      luggageType: v.options.luggageType,
      maxWeightKg: v.options.maxWeightKg,
      activityIds: v.activities.activityIds,
      draft,
      notes: v.options.notes || null,
    };
    this.saving.set(true);
    this.serverError.set(null);
    const call = this.isEdit() ? this.store.update(+this.id()!, request) : this.store.create(request);
    call.subscribe({
      next: (trip) => {
        this.notify.success(this.isEdit() ? 'Voyage modifié.' : draft ? 'Brouillon enregistré.' : 'Votre valise est prête à être préparée !');
        const toPacking = !draft && (!this.isEdit() || this.editingDraft());
        this.router.navigate(toPacking ? ['/voyages', trip.id, 'valise'] : ['/voyages', trip.id]);
      },
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        const fields = err.error?.fieldErrors as Record<string, string> | undefined;
        this.serverError.set(fields && Object.keys(fields).length ? Object.values(fields).join(' ') : err.error?.message ?? 'Enregistrement impossible.');
      },
    });
  }

  private fill(trip: Trip): void {
    this.editingDraft.set(trip.status === 'BROUILLON');
    this.form.setValue({
      destination: { destinationId: trip.destination.id, city: trip.city ?? '', startDate: trip.startDate, endDate: trip.endDate },
      activities: { tripTypes: [...trip.tripTypes], activityIds: trip.activities.map((a) => a.id) },
      options: { luggageType: trip.luggageType, maxWeightKg: trip.maxWeightKg, title: trip.title, notes: trip.notes ?? '' },
    });
  }
}
