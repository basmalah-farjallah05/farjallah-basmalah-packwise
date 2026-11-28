import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, effect, inject, input, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { LuggageType, TRIP_TYPE_OPTIONS, TripType } from '../../core/models';
import { AuthService } from '../../core/services/auth.service';
import { NotificationService } from '../../core/services/notification.service';
import { ChipOption, ChipSelectComponent } from '../../shared/components/chip-select.component';
import { LandscapeComponent } from '../../shared/components/landscape.component';

/** Mon profil (US12) : informations et préférences de voyage, qui pré-remplissent l'assistant. */
@Component({
  selector: 'app-profile-page',
  imports: [ReactiveFormsModule, ChipSelectComponent, LandscapeComponent],
  templateUrl: './profile.page.html',
  styleUrl: './profile.page.scss',
})
export class ProfilePage implements OnInit {
  auth = inject(AuthService);
  private notify = inject(NotificationService);

  /** Paramètre ?onglet=preferences (lien « Paramètres » du menu). */
  onglet = input<string>();
  readonly tab = signal<'infos' | 'preferences'>('infos');
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);

  readonly typeOptions: ChipOption<TripType>[] = TRIP_TYPE_OPTIONS;

  readonly form = new FormGroup({
    name: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(100)] }),
    preferredTripTypes: new FormControl<TripType[]>([], { nonNullable: true }),
    luggageType: new FormControl<LuggageType>('CABINE', { nonNullable: true }),
    language: new FormControl('fr', { nonNullable: true }),
  });

  constructor() {
    effect(() => this.tab.set(this.onglet() === 'preferences' ? 'preferences' : 'infos'));
  }

  ngOnInit(): void {
    const u = this.auth.user();
    if (u) this.form.setValue({ name: u.name, preferredTripTypes: u.preferredTripTypes, luggageType: u.luggageType, language: u.language });
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.error.set(null);
    this.auth.updateProfile(this.form.getRawValue()).subscribe({
      next: () => {
        this.saving.set(false);
        this.notify.success('Préférences enregistrées.');
      },
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        this.error.set(err.error?.message ?? 'Enregistrement impossible.');
      },
    });
  }
}
