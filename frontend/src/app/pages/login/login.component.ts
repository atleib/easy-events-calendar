import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { apiErrorMessage } from '../../core/api-error';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <section class="auth-page">
      <form class="card auth-card" [formGroup]="form" (ngSubmit)="submit()">
        <img src="icons/icon-192.png" alt="" width="64" height="64" class="logo" />
        <h1>Easy Events</h1>
        <p class="muted">Log in to see your calendar.</p>

        <label>Username
          <input formControlName="username" autocomplete="username" />
        </label>
        <label>Password
          <input type="password" formControlName="password" autocomplete="current-password" />
        </label>

        @if (error()) {
          <p class="error" role="alert">{{ error() }}</p>
        }

        <button class="btn primary" type="submit" [disabled]="loading()">
          {{ loading() ? 'Logging in…' : 'Log in' }}
        </button>
        <p class="muted center">New here? <a routerLink="/register">Create an account</a></p>
      </form>
    </section>
  `,
})
export class LoginComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly form = inject(FormBuilder).nonNullable.group({
    username: ['', Validators.required],
    password: ['', Validators.required],
  });
  readonly error = signal('');
  readonly loading = signal(false);

  submit(): void {
    const { username, password } = this.form.getRawValue();
    if (!username.trim() && !password) return this.error.set('Please enter a username and password');
    if (!password) return this.error.set('Please enter a password');
    if (!username.trim()) return this.error.set('Please enter a username');

    this.loading.set(true);
    this.error.set('');
    this.auth.login(username.trim(), password).subscribe({
      next: () => this.router.navigateByUrl('/calendar'),
      error: (err) => {
        this.error.set(apiErrorMessage(err, 'Invalid login credentials'));
        this.loading.set(false);
      },
    });
  }
}
