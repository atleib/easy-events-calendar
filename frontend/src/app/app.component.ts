import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    @if (auth.user(); as user) {
      <header class="topbar">
        <a routerLink="/calendar" class="brand">
          <img src="icons/icon-192.png" alt="" width="28" height="28" />
          Easy Events
        </a>
        <nav>
          <a routerLink="/calendar" routerLinkActive="active">Calendar</a>
          <a routerLink="/events" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }">All events</a>
          <a routerLink="/events/new" routerLinkActive="active">Add event</a>
        </nav>
        <div class="who">
          <span>{{ user.displayName }}</span>
          <button type="button" class="btn ghost" (click)="logout()">Log out</button>
        </div>
      </header>
    }
    <main>
      <router-outlet />
    </main>
  `,
})
export class AppComponent {
  protected readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  logout(): void {
    if (confirm('Are you sure you want to log out?')) {
      this.auth.logout();
      this.router.navigateByUrl('/login');
    }
  }
}
