import { TestBed } from '@angular/core/testing';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { AuthService } from './auth.service';
import { authInterceptor } from './auth.interceptor';

describe('AuthService', () => {
  let service: AuthService;
  let httpTestingController: HttpTestingController;

  beforeEach(() => {
    document.cookie = 'XSRF-TOKEN=; Max-Age=0; path=/';
    document.cookie = 'XSRF-TOKEN=test-token; path=/';

    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });

    service = TestBed.inject(AuthService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
    document.cookie = 'XSRF-TOKEN=; Max-Age=0; path=/';
  });

  it('fetches CSRF protection before logging in and stores the returned user', () => {
    let response: { id: number; email: string } | undefined;
    service.login('user@example.com', 'correct-password').subscribe(user => {
      response = user;
    });

    const csrfRequest = httpTestingController.expectOne(
      'http://localhost:8080/api/auth/csrf',
    );
    expect(csrfRequest.request.method).toBe('GET');
    expect(csrfRequest.request.withCredentials).toBe(true);
    csrfRequest.flush({ token: 'test-token' });

    const loginRequest = httpTestingController.expectOne(
      'http://localhost:8080/api/auth/login',
    );
    expect(loginRequest.request.method).toBe('POST');
    expect(loginRequest.request.withCredentials).toBe(true);
    expect(loginRequest.request.headers.get('X-XSRF-TOKEN')).toBe('test-token');
    loginRequest.flush({ id: 1, email: 'user@example.com' });

    expect(response).toEqual({ id: 1, email: 'user@example.com' });
    expect(service.currentUser()).toEqual({ id: 1, email: 'user@example.com' });
  });
});
