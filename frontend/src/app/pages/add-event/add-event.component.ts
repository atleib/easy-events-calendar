import { Component, OnInit, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Location } from '@angular/common';
import { Router } from '@angular/router';
import { EventService } from '../../core/event.service';
import { toIsoDate } from '../../core/dates';
import { apiErrorMessage } from '../../core/api-error';

/** Port of AddEventController. Opened from the calendar with ?date=YYYY-MM-DD. */
@Component({
  selector: 'app-add-event',
  imports: [ReactiveFormsModule],
  template: `
    <section class="auth-page">
      <form class="card auth-card wide" [formGroup]="form" (ngSubmit)="submit()">
        <h1>Add an event</h1>
        <div class="row">
          <label>Date
            <input type="date" formControlName="date" />
          </label>
          <label>Time
            <input type="time" formControlName="time" />
          </label>
        </div>
        <label>Description
          <input formControlName="description" maxlength="500" />
        </label>
        <label>Notes <span class="muted">(optional)</span>
          <textarea formControlName="notes" rows="4" maxlength="2000"></textarea>
        </label>

        @if (error()) {
          <p class="error" role="alert">{{ error() }}</p>
        }

        <div class="row end">
          <button type="button" class="btn ghost" (click)="cancel()">Cancel</button>
          <button type="submit" class="btn primary" [disabled]="saving()">{{ saving() ? 'Saving…' : 'Add' }}</button>
        </div>
      </form>
    </section>
  `,
})
export class AddEventComponent implements OnInit {
  private readonly eventsApi = inject(EventService);
  private readonly router = inject(Router);
  private readonly location = inject(Location);

  /** Bound from the ?date= query param (withComponentInputBinding). */
  readonly date = input<string>();

  readonly form = inject(FormBuilder).nonNullable.group({
    date: [toIsoDate(new Date()), Validators.required],
    time: ['09:00', Validators.required],
    description: ['', Validators.required],
    notes: [''],
  });
  readonly error = signal('');
  readonly saving = signal(false);

  ngOnInit(): void {
    const d = this.date();
    if (d && /^\d{4}-\d{2}-\d{2}$/.test(d)) this.form.controls.date.setValue(d);
  }

  submit(): void {
    const v = this.form.getRawValue();
    if (!v.date || !v.time || !v.description.trim()) return this.error.set('Please fill out everything');

    this.saving.set(true);
    this.eventsApi
      .create({ date: v.date, time: v.time, description: v.description.trim(), notes: v.notes.trim() || null })
      .subscribe({
        next: () => this.router.navigate(['/calendar'], { queryParams: { date: v.date } }),
        error: (err) => {
          this.error.set(apiErrorMessage(err));
          this.saving.set(false);
        },
      });
  }

  cancel(): void {
    this.location.back();
  }
}
