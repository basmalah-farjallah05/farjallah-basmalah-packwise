import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../core/services/auth.service';
import { LandscapeComponent } from '../../shared/components/landscape.component';
import { LogoComponent } from '../../shared/components/logo.component';
import { matchValidator } from '../../shared/validators/match.validator';

/** Écran Connexion / Inscription (formulaires réactifs). */
@Component({
  selector: 'app-auth-page',
  imports: [ReactiveFormsModule, LandscapeComponent, LogoComponent],
  templateUrl: './auth.page.html',
  styleUrl: './auth.page.scss',
})
export class AuthPage {
  private auth = inject(AuthService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);

  readonly tab = signal<'login' | 'register'>('login');
  readonly showPassword = signal(false);
  readonly loading = signal(false);
  readonly serverError = signal<string | null>(null);

  readonly loginForm = new FormGroup({
    email: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.email] }),
    password: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    remember: new FormControl(true, { nonNullable: true }),
  });

  readonly registerForm = new FormGroup(
    {
      name: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(100)] }),
      email: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.email] }),
      password: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.minLength(8)] }),
      confirmPassword: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    },
    { validators: matchValidator('password', 'confirmPassword') },
  );

  switchTab(tab: 'login' | 'register'): void {
    this.tab.set(tab);
    this.serverError.set(null);
  }

  /** Affiche l'erreur d'un champ seulement après que l'utilisateur l'a touché. */
  invalid(form: FormGroup, name: string): boolean {
    const c = form.get(name)!;
    return c.invalid && (c.touched || c.dirty);
  }

  login(): void {
    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }
    const { email, password, remember } = this.loginForm.getRawValue();
    this.submit(this.auth.login(email, password, remember));
  }

  register(): void {
    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }
    const { name, email, password, confirmPassword } = this.registerForm.getRawValue();
    this.submit(this.auth.register(name, email, password, confirmPassword));
  }

  private submit(request: ReturnType<AuthService['login']>): void {
    this.loading.set(true);
    this.serverError.set(null);
    request.subscribe({
      next: () => {
        const back = this.route.snapshot.queryParamMap.get('retour');
        this.router.navigateByUrl(back && back.startsWith('/') ? back : '/accueil');
      },
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);
        const fields = err.error?.fieldErrors as Record<string, string> | undefined;
        const detail = fields && Object.keys(fields).length ? Object.values(fields).join(' ') : null;
        this.serverError.set(detail ?? err.error?.message ?? 'Une erreur est survenue.');
      },
    });
  }
}
