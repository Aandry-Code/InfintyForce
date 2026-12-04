import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, provideRouter, RouterStateSnapshot, UrlTree } from '@angular/router';
import { roleGuard } from './role.guard';

describe('roleGuard', () => {
  afterEach(() => {
    localStorage.clear();
  });

  it('should redirect socio attempting to access admin route back to /socio-dashboard', () => {
    localStorage.setItem('ifg_token', 'socio-token');
    localStorage.setItem(
      'ifg_user',
      JSON.stringify({
        id: 3,
        nombre: 'Alex Rivera',
        email: 'socio@infiniteforce.com',
        rol: 'socio',
      })
    );

    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });

    const route = { data: { roles: ['admin'] } } as unknown as ActivatedRouteSnapshot;
    const state = {} as RouterStateSnapshot;

    const result = TestBed.runInInjectionContext(() => roleGuard(route, state));
    expect(result instanceof UrlTree).toBe(true);
    expect((result as UrlTree).toString()).toBe('/socio-dashboard');
  });

  it('should allow entrenador to access socio route', () => {
    localStorage.setItem('ifg_token', 'coach-token');
    localStorage.setItem(
      'ifg_user',
      JSON.stringify({
        id: 2,
        nombre: 'Carlos Entrenador',
        email: 'entrenador@infiniteforce.com',
        rol: 'entrenador',
      })
    );

    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });

    const route = { data: { roles: ['socio', 'entrenador'] } } as unknown as ActivatedRouteSnapshot;
    const state = {} as RouterStateSnapshot;

    const result = TestBed.runInInjectionContext(() => roleGuard(route, state));
    expect(result).toBe(true);
  });
});
