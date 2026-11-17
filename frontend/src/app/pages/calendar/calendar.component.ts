import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { EventService } from '../../core/event.service';
import { CalendarEvent } from '../../core/models';
import { formatLongDate, formatTime, parseIsoDate, toIsoDate } from '../../core/dates';
import { apiErrorMessage } from '../../core/api-error';

interface DayCell {
  iso: string;
  day: number;
  inMonth: boolean;
  isToday: boolean;
  events: CalendarEvent[];
}

const WEEKDAYS = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];

/** Port of CalendarPageController: 6x7 month grid, prev/next month, events for the selected day. */
@Component({
  selector: 'app-calendar',
  imports: [RouterLink],
  template: `
    <section class="calendar-page">
      <div class="card month">
        <div class="month-head">
          <h1>Welcome {{ auth.user()?.displayName }}</h1>
          <div class="month-nav">
            <button type="button" class="btn ghost" (click)="shiftMonth(-1)" aria-label="Previous month">‹</button>
            <h2>{{ monthLabel() }}</h2>
            <button type="button" class="btn ghost" (click)="shiftMonth(1)" aria-label="Next month">›</button>
            <button type="button" class="btn ghost small" (click)="goToday()">Today</button>
          </div>
        </div>

        <div class="grid weekdays">
          @for (w of weekdays; track w) {
            <div>{{ w }}</div>
          }
        </div>
        <div class="grid days">
          @for (cell of cells(); track cell.iso) {
            <button
              type="button"
              class="day"
              [class.out]="!cell.inMonth"
              [class.today]="cell.isToday"
              [class.selected]="cell.iso === selected()"
              (click)="selected.set(cell.iso)"
            >
              <span class="num">{{ cell.day }}</span>
              @if (cell.events.length) {
                <span class="dots" [attr.aria-label]="cell.events.length + ' events'">
                  @for (e of cell.events.slice(0, 3); track e.id) {
                    <i></i>
                  }
                </span>
              }
            </button>
          }
        </div>
        @if (error()) {
          <p class="error">{{ error() }}</p>
        }
      </div>

      <aside class="card day-panel">
        <h3>Here are your events for {{ longDate(selected()) }}:</h3>
        @for (e of selectedEvents(); track e.id) {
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
        } @empty {
          <p class="muted">There are no events on this day.</p>
        }
        <a class="btn primary" routerLink="/events/new" [queryParams]="{ date: selected() }">Add event</a>
      </aside>
    </section>
  `,
})
export class CalendarComponent implements OnInit {
  protected readonly auth = inject(AuthService);
  private readonly eventsApi = inject(EventService);

  /** Optional ?date=YYYY-MM-DD to open on a specific day (used after adding an event). */
  readonly date = input<string>();

  readonly weekdays = WEEKDAYS;
  readonly fmtTime = formatTime;
  readonly longDate = formatLongDate;

  /** First day of the month being shown. */
  readonly month = signal(firstOfMonth(new Date()));
  readonly selected = signal(toIsoDate(new Date()));
  readonly events = signal<CalendarEvent[]>([]);
  readonly error = signal('');

  readonly monthLabel = computed(() =>
    this.month().toLocaleDateString(undefined, { month: 'long', year: 'numeric' }),
  );

  readonly cells = computed<DayCell[]>(() => {
    const first = this.month();
    const start = new Date(first);
    start.setDate(1 - first.getDay()); // back up to Sunday
    const today = toIsoDate(new Date());
    const byDay = new Map<string, CalendarEvent[]>();
    for (const e of this.events()) {
      byDay.set(e.date, [...(byDay.get(e.date) ?? []), e]);
    }
    return Array.from({ length: 42 }, (_, i) => {
      const d = new Date(start);
      d.setDate(start.getDate() + i);
      const iso = toIsoDate(d);
      return {
        iso,
        day: d.getDate(),
        inMonth: d.getMonth() === first.getMonth(),
        isToday: iso === today,
        events: byDay.get(iso) ?? [],
      };
    });
  });

  readonly selectedEvents = computed(() => this.events().filter((e) => e.date === this.selected()));

  ngOnInit(): void {
    const d = this.date();
    if (d && /^\d{4}-\d{2}-\d{2}$/.test(d)) {
      this.month.set(firstOfMonth(parseIsoDate(d)));
      this.selected.set(d);
    }
    this.load();
  }

  shiftMonth(delta: number): void {
    const m = this.month();
    this.month.set(new Date(m.getFullYear(), m.getMonth() + delta, 1));
    this.load();
  }

  goToday(): void {
    this.month.set(firstOfMonth(new Date()));
    this.selected.set(toIsoDate(new Date()));
    this.load();
  }

  remove(e: CalendarEvent): void {
    if (!confirm(`Delete "${e.description}"?`)) return;
    this.eventsApi.delete(e.id).subscribe({
      next: () => this.events.update((list) => list.filter((x) => x.id !== e.id)),
      error: (err) => this.error.set(apiErrorMessage(err)),
    });
  }

  private load(): void {
    const cells = this.cells();
    this.eventsApi.list(cells[0].iso, cells[cells.length - 1].iso).subscribe({
      next: (list) => {
        this.events.set(list);
        this.error.set('');
      },
      error: (err) => this.error.set(apiErrorMessage(err)),
    });
  }
}

function firstOfMonth(d: Date): Date {
  return new Date(d.getFullYear(), d.getMonth(), 1);
}
