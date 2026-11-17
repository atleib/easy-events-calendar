import { Routes } from '@angular/router';
import { authGuard, guestGuard } from './core/auth.guard';

// Same screens as the JavaFX app: WelcomePage, NewUser, CalendarPage, AllEvents, AddEvent.
// (DeleteEvent is now a delete button on each event.)
export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'calendar' },
  {
    path: 'login',
    canActivate: [guestGuard],
    loadComponent: () => import('./pages/login/login.component').then((m) => m.LoginComponent),
  },
  {
    path: 'register',
    canActivate: [guestGuard],
    loadComponent: () => import('./pages/register/register.component').then((m) => m.RegisterComponent),
  },
  {
    path: 'calendar',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/calendar/calendar.component').then((m) => m.CalendarComponent),
  },
  {
    path: 'events',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/events/events.component').then((m) => m.EventsComponent),
  },
  {
    path: 'events/new',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/add-event/add-event.component').then((m) => m.AddEventComponent),
  },
  { path: '**', redirectTo: 'calendar' },
];
