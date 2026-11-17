import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { CalendarEvent, EventInput } from './models';

@Injectable({ providedIn: 'root' })
export class EventService {
  private readonly http = inject(HttpClient);

  list(from?: string, to?: string): Observable<CalendarEvent[]> {
    let params = new HttpParams();
    if (from && to) params = params.set('from', from).set('to', to);
    return this.http.get<CalendarEvent[]>('/api/events', { params });
  }

  create(event: EventInput): Observable<CalendarEvent> {
    return this.http.post<CalendarEvent>('/api/events', event);
  }

  update(id: number, event: EventInput): Observable<CalendarEvent> {
    return this.http.put<CalendarEvent>(`/api/events/${id}`, event);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`/api/events/${id}`);
  }
}
