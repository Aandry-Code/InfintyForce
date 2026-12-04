import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { vi } from 'vitest';
import { environment } from '../../../environments/environment';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;
  let router: Router;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('should store JWT and navigate to role dashboard on login', () => {
    const navigateSpy = vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);

    service.login('  SOCIO@InfiniteForce.com ', 'socio123').subscribe((res) => {
      expect(res.success).toBe(true);
      expect(service.isAuthenticated()).toBe(true);
      expect(service.currentUser()?.rol).toBe('socio');
    });

    const req = httpMock.expectOne(`${environment.apiUrl}/auth/login`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body.email).toBe('socio@infiniteforce.com');

    req.flush({
      success: true,
      token: 'jwt-test-token',
      tokenType: 'Bearer',
      user: {
        id: 3,
        nombre: 'Alex Rivera',
        email: 'socio@infiniteforce.com',
        rol: 'socio',
      },
    });

    expect(localStorage.getItem('ifg_token')).toBe('jwt-test-token');
    expect(navigateSpy).toHaveBeenCalledWith('/socio-dashboard');
  });

  it('should grant entrenador access to socio routes and block socio from admin routes', () => {
    localStorage.setItem('ifg_token', 'tok-coach');
    localStorage.setItem(
      'ifg_user',
      JSON.stringify({
        id: 2,
        nombre: 'Carlos Entrenador',
        email: 'entrenador@infiniteforce.com',
        rol: 'entrenador',
      })
    );

    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    const coachService = TestBed.inject(AuthService);

    expect(coachService.hasAccess(['socio'])).toBe(true);
    expect(coachService.hasAccess(['entrenador'])).toBe(true);
    expect(coachService.hasAccess(['admin'])).toBe(false);
  });

  it('should clear session when verifySession receives 401', () => {
    localStorage.setItem('ifg_token', 'expired-token');
    localStorage.setItem(
      'ifg_user',
      JSON.stringify({ id: 3, nombre: 'Alex', email: 'socio@infiniteforce.com', rol: 'socio' })
    );

    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    const freshService = TestBed.inject(AuthService);
    const freshHttpMock = TestBed.inject(HttpTestingController);

    let verifiedResult: boolean | undefined;
    freshService.verifySession().subscribe((ok) => {
      verifiedResult = ok;
    });

    const req = freshHttpMock.expectOne(`${environment.apiUrl}/auth/me`);
    req.flush({ success: false, message: 'No autenticado' }, { status: 401, statusText: 'Unauthorized' });

    expect(verifiedResult).toBe(false);
    expect(freshService.isAuthenticated()).toBe(false);
    expect(localStorage.getItem('ifg_token')).toBeNull();
    freshHttpMock.verify();
  });
});
