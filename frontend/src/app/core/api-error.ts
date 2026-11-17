import { HttpErrorResponse } from '@angular/common/http';

/** The API always returns {"message": "..."} on errors. */
export function apiErrorMessage(err: unknown, fallback = 'Something went wrong. Please try again.'): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) return 'Cannot reach the server.';
    const msg = (err.error as { message?: string } | null)?.message;
    if (msg) return msg;
  }
  return fallback;
}
