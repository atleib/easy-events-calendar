import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { EventService } from '../../core/event.service';
import { CalendarEvent } from '../../core/models';
import { formatLongDate, formatTime, toIsoDate } from '../../core/dates';
import { apiErrorMessage } from '../../core/api-error';

/** Port of AllEventsController + DeleteEventController. */
@Component({
  selector: 'app-events',
  imports: [RouterLink],
  template: `
    <section class="card list-page">
      <div class="list-head">
        <h1>All events</h1>
        <label class="inline">
          <input type="checkbox" [checked]="showPast()" (change)="showPast.set(!showPast())" />
          Show past events
        </label>
        <a class="btn primary" routerLink="/events/new">Add event</a>
      </div>

      @if (error()) {
        <p class="error">{{ error() }}</p>
      }

      @for (group of groups(); track group.date) {
        <h2 class="group-date">{{ longDate(group.date) }}</h2>
        @for (e of group.events; track e.id) {
          <article class="event">
            <div class="event-time">{{ fmtTime(e.time) }}</div>
            <div class="event-body">
              <strong>{{ e.description }}</strong>
              @if (e.notes) {
                <p class="muted">{{ e.notes }}</p>
              }
            </div>
            <button type="button" class="btn danger small" (click)="remove(e)">Delete</button>
          </article>
        }
      } @empty {
        @if (loaded()) {
          <p class="muted">There are no events to display.</p>
        }
      }
    </section>
  `,
})
export class EventsComponent {
  private readonly eventsApi = inject(EventService);

  readonly fmtTime = formatTime;
  readonly longDate = formatLongDate;
  readonly events = signal<CalendarEvent[]>([]);
  readonly showPast = signal(false);
  readonly loaded = signal(false);
  readonly error = signal('');

  /** Events arrive sorted by date then time from the API; group them by day. */
  readonly groups = computed(() => {
    const today = toIsoDate(new Date());
    const groups: { date: string; events: CalendarEvent[] }[] = [];
    for (const e of this.events()) {
      if (!this.showPast() && e.date < today) continue;
      const last = groups[groups.length - 1];
      if (last?.date === e.date) last.events.push(e);
      else groups.push({ date: e.date, events: [e] });
    }
    return groups;
  });

  constructor() {
    this.eventsApi.list().subscribe({
      next: (list) => {
        this.events.set(list);
        this.loaded.set(true);
      },
      error: (err) => this.error.set(apiErrorMessage(err)),
    });
  }

  remove(e: CalendarEvent): void {
    if (!confirm(`Delete "${e.description}"?`)) return;
    this.eventsApi.delete(e.id).subscribe({
      next: () => this.events.update((list) => list.filter((x) => x.id !== e.id)),
      error: (err) => this.error.set(apiErrorMessage(err)),
    });
  }
}
