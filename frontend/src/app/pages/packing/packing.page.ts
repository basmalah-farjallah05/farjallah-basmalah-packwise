import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, input, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Advice, PackingItem } from '../../core/models';
import { NotificationService } from '../../core/services/notification.service';
import { ReferenceService } from '../../core/services/reference.service';
import { TripService } from '../../core/services/trip.service';
import { PackingStore } from '../../core/state/packing.store';
import { ConfirmDialogComponent } from '../../shared/components/confirm-dialog.component';
import { ItemRowComponent } from '../../shared/components/item-row.component';
import { ProgressRingComponent } from '../../shared/components/progress-ring.component';
import { WeightPipe } from '../../shared/pipes/weight.pipe';

/**
 * « Ma valise intelligente » (US03, US04, US08, US09) : préparation de la valise.
 * L'état (objets, pourcentage, poids...) est dans le PackingStore (Signals).
 */
@Component({
  selector: 'app-packing-page',
  imports: [ReactiveFormsModule, RouterLink, ItemRowComponent, ProgressRingComponent, ConfirmDialogComponent, WeightPipe],
  templateUrl: './packing.page.html',
  styleUrl: './packing.page.scss',
})
export class PackingPage implements OnInit {
  store = inject(PackingStore);
  private tripApi = inject(TripService);
  private refs = inject(ReferenceService);
  private notify = inject(NotificationService);
  private router = inject(Router);

  id = input.required<string>();

  readonly categories = toSignal(this.refs.categories$, { initialValue: [] });
  readonly advice = signal<Advice | null>(null);
  readonly formOpen = signal(false);
  readonly editing = signal<PackingItem | null>(null);
  readonly toDelete = signal<PackingItem | null>(null);
  readonly formError = signal<string | null>(null);
  readonly collapsed = signal<Set<string>>(new Set());

  /** Formulaire réactif d'ajout / modification d'un objet (US08). */
  readonly itemForm = new FormGroup({
    name: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(100)] }),
    categoryId: new FormControl<number | null>(null, Validators.required),
    quantity: new FormControl(1, { nonNullable: true, validators: [Validators.required, Validators.min(1), Validators.max(99)] }),
    weightGrams: new FormControl(100, { nonNullable: true, validators: [Validators.required, Validators.min(0), Validators.max(30000)] }),
  });

  ngOnInit(): void {
    this.store.load(+this.id());
    this.tripApi.advice(+this.id()).subscribe((a) => this.advice.set(a));
  }

  toggleGroup(name: string): void {
    this.collapsed.update((set) => {
      const next = new Set(set);
      next.has(name) ? next.delete(name) : next.add(name);
      return next;
    });
  }

  openAdd(): void {
    this.editing.set(null);
    this.formError.set(null);
    this.itemForm.reset({ name: '', categoryId: this.categories()[0]?.id ?? null, quantity: 1, weightGrams: 100 });
    this.formOpen.set(true);
  }

  openEdit(item: PackingItem): void {
    this.editing.set(item);
    this.formError.set(null);
    this.itemForm.reset({ name: item.name, categoryId: item.category.id, quantity: item.quantity, weightGrams: item.weightGrams });
    this.formOpen.set(true);
  }

  saveItem(): void {
    if (this.itemForm.invalid) {
      this.itemForm.markAllAsTouched();
      return;
    }
    const v = this.itemForm.getRawValue();
    const request = { name: v.name, categoryId: v.categoryId!, quantity: v.quantity, weightGrams: v.weightGrams };
    const editing = this.editing();
    const call = editing ? this.store.update(editing.id, { ...request, packed: editing.packed, owned: editing.owned }) : this.store.add(request);
    call.subscribe({
      next: () => {
        this.notify.success(editing ? 'Objet modifié.' : 'Objet ajouté à la valise.');
        this.formOpen.set(false);
      },
      // 400 : ex. poids maximum dépassé -> message de l'API affiché dans le formulaire
      error: (err: HttpErrorResponse) => this.formError.set(err.error?.message ?? 'Enregistrement impossible.'),
    });
  }

  confirmRemove(): void {
    const item = this.toDelete();
    if (!item) return;
    this.store.remove(item).subscribe(() => {
      this.notify.success(`« ${item.name} » retiré de la valise.`);
      this.toDelete.set(null);
    });
  }

  /** « Je ne l'ai pas » : l'objet devient manquant ; s'il a des alternatives, on les propose tout de suite. */
  setOwned(item: PackingItem, owned: boolean): void {
    this.store.setOwned(item, owned).subscribe((saved) => {
      if (!owned && saved.hasAlternatives) {
        this.router.navigate(['/voyages', saved.tripId, 'objets', saved.id, 'alternatives']);
      } else if (!owned) {
        this.notify.info(`« ${item.name} » est marqué comme manquant.`);
      }
    });
  }

  openAlternatives(item: PackingItem): void {
    this.router.navigate(['/voyages', item.tripId, 'objets', item.id, 'alternatives']);
  }

  regenerate(): void {
    this.store.regenerate().subscribe(() => this.notify.success('Valise régénérée (vos objets ajoutés à la main sont conservés).'));
  }

  invalid(name: string): boolean {
    const c = this.itemForm.get(name)!;
    return c.invalid && c.touched;
  }
}
