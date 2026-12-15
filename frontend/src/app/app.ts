import { Component, Inject, signal } from '@angular/core';
import { CommonModule, DOCUMENT } from '@angular/common';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { AuthService } from './auth/auth.service';

@Component({
  imports: [CommonModule, RouterLink, RouterOutlet],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  private readonly themeStorageKey = 'posts-crud-app-theme';
  readonly isDarkMode = signal(false);
  readonly isLoggingOut = signal(false);
  readonly logoutError = signal('');

  constructor(
    readonly authService: AuthService,
    private readonly router: Router,
    @Inject(DOCUMENT) private readonly document: Document,
  ) {
    const savedTheme =
      this.document.defaultView?.localStorage.getItem(this.themeStorageKey);
    this.setDarkMode(savedTheme === 'dark');
  }

  toggleDarkMode(): void {
    const isDarkMode = !this.isDarkMode();
    this.setDarkMode(isDarkMode);
    this.document.defaultView?.localStorage.setItem(
      this.themeStorageKey,
      isDarkMode ? 'dark' : 'light',
    );
  }

  private setDarkMode(isDarkMode: boolean): void {
    this.isDarkMode.set(isDarkMode);
    this.document.documentElement.setAttribute(
      'data-bs-theme',
      isDarkMode ? 'dark' : 'light',
    );
  }

  logout(): void {
    if (this.isLoggingOut()) {
      return;
    }

    this.isLoggingOut.set(true);
    this.logoutError.set('');
    this.authService.logout().subscribe({
      next: () => {
        this.isLoggingOut.set(false);
        void this.router.navigateByUrl('/login');
      },
      error: () => {
        this.isLoggingOut.set(false);
        this.logoutError.set('Could not log out. Please try again.');
      },
    });
  }
}
