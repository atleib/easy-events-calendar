import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { apiErrorMessage } from '../../core/api-error';

@Component({
  selector: 'app-register',
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <section class="auth-page">
      <form class="card auth-card" [formGroup]="form" (ngSubmit)="submit()">
        <h1>Create an account</h1>

        <label>Your name
          <input formControlName="displayName" autocomplete="name" />
        </label>
        <label>Email
          <input type="email" formControlName="email" autocomplete="email" />
        </label>
        <label>Username
          <input formControlName="username" autocomplete="username" />
        </label>
        <label>Password <span class="muted">(at least 8 characters)</span>
          <input type="password" formControlName="password" autocomplete="new-password" />
        </label>
        <label>Confirm password
          <input type="password" formControlName="confirmPassword" autocomplete="new-password" />
        </label>

        @if (error()) {
          <p class="error" role="alert">{{ error() }}</p>
        }

        <button class="btn primary" type="submit" [disabled]="loading()">
          {{ loading() ? 'Creating…' : 'Create account' }}
        </button>
        <p class="muted center">Already have an account? <a routerLink="/login">Log in</a></p>
      </form>
    </section>
  `,
})
export class RegisterComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly form = inject(FormBuilder).nonNullable.group({
    displayName: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    username: ['', Validators.required],
    password: ['', [Validators.required, Validators.minLength(8)]],
    confirmPassword: ['', Validators.required],
  });
  readonly error = signal('');
  readonly loading = signal(false);

  submit(): void {
    const v = this.form.getRawValue();
    if (this.form.invalid) {
      if (Object.values(v).some((x) => !x.trim())) return this.error.set('Please fill out everything');
      if (this.form.controls.email.invalid) return this.error.set('Please enter a valid email');
      return this.error.set('Password must be at least 8 characters');
    }
    if (v.password !== v.confirmPassword) return this.error.set('Passwords do not match');

    this.loading.set(true);
    this.error.set('');
    this.auth
      .register({ username: v.username.trim(), password: v.password, displayName: v.displayName.trim(), email: v.email.trim() })
      .subscribe({
        next: () => this.router.navigateByUrl('/calendar'),
        error: (err) => {
          this.error.set(apiErrorMessage(err));
          this.loading.set(false);
        },
      });
  }
}
