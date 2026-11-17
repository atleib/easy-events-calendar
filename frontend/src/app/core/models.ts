export interface User {
  username: string;
  displayName: string;
  email: string;
}

export interface AuthResponse {
  token: string;
  user: User;
}

export interface CalendarEvent {
  id: number;
  /** ISO date, e.g. 2026-11-05 */
  date: string;
  /** 24h time, e.g. 14:30 */
  time: string;
  description: string;
  notes: string | null;
}

export type EventInput = Omit<CalendarEvent, 'id'>;
