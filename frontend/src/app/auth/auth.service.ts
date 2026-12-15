import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, signal } from '@angular/core';
import { Observable, catchError, of, switchMap, tap, throwError } from 'rxjs';

export interface AuthUser {
  id: number;
  email: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly apiUrl = 'http://localhost:8080/api';
  private readonly userState = signal<AuthUser | null>(null);
  readonly currentUser = this.userState.asReadonly();

  constructor(private readonly http: HttpClient) {}

  register(email: string, password: string): Observable<AuthUser> {
    return this.fetchCsrfToken().pipe(
      switchMap(() =>
        this.http.post<AuthUser>(
          `${this.apiUrl}/auth/register`,
          { email, password },
        ),
      ),
    );
  }

  login(email: string, password: string): Observable<AuthUser> {
    return this.fetchCsrfToken().pipe(
      switchMap(() =>
        this.http.post<AuthUser>(
          `${this.apiUrl}/auth/login`,
          { email, password },
        ),
      ),
      tap(user => this.userState.set(user)),
    );
  }

  loadCurrentUser(): Observable<AuthUser | null> {
    return this.http.get<AuthUser>(`${this.apiUrl}/auth/me`).pipe(
      tap(user => this.userState.set(user)),
      catchError((error: HttpErrorResponse) => {
        if (error.status === 401) {
          this.userState.set(null);
          return of(null);
        }
        return throwError(() => error);
      }),
    );
  }

  logout(): Observable<void> {
    return this.fetchCsrfToken().pipe(
      switchMap(() => this.http.post<void>(`${this.apiUrl}/auth/logout`, {})),
      tap(() => this.userState.set(null)),
    );
  }

  private fetchCsrfToken(): Observable<unknown> {
    return this.http.get(`${this.apiUrl}/auth/csrf`);
  }
}
