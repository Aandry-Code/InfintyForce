import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, catchError, finalize, map, of, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  AuthMeResponse,
  LoginRequest,
  LoginResponse,
  UserRole,
  UserSummary,
} from '../models/auth.model';

const TOKEN_STORAGE_KEY = 'ifg_token';
const USER_STORAGE_KEY = 'ifg_user';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly _currentUser = signal<UserSummary | null>(this.loadStoredUser());
  private readonly _isLoading = signal<boolean>(false);

  readonly currentUser = this._currentUser.asReadonly();
  readonly isLoading = this._isLoading.asReadonly();
  readonly isAuthenticated = computed(() => this._currentUser() !== null && !!this.getToken());

  getToken(): string | null {
    try {
      return localStorage.getItem(TOKEN_STORAGE_KEY);
    } catch {
      return null;
    }
  }

  getDashboardRoute(rol?: UserRole): string {
    const targetRol = rol ?? this._currentUser()?.rol;
    switch (targetRol) {
      case 'admin':
        return '/admin-dashboard';
      case 'entrenador':
        return '/entrenador-dashboard';
      case 'socio':
        return '/socio-dashboard';
      default:
        return '/login';
    }
  }

  login(email: string, password: string): Observable<LoginResponse> {
    this._isLoading.set(true);
    const payload: LoginRequest = {
      email: email.trim().toLowerCase(),
      password,
    };

    return this.http.post<LoginResponse>(`${environment.apiUrl}/auth/login`, payload).pipe(
      tap((response) => {
        if (response.success && response.token && response.user) {
          this.persistSession(response.token, response.user);
          void this.router.navigateByUrl(this.getDashboardRoute(response.user.rol));
        }
      }),
      finalize(() => this._isLoading.set(false))
    );
  }

  verifySession(): Observable<boolean> {
    const token = this.getToken();
    if (!token) {
      this.clearSession();
      return of(false);
    }

    return this.http.get<AuthMeResponse>(`${environment.apiUrl}/auth/me`).pipe(
      tap((res) => {
        if (res.success && res.authenticated && res.user) {
          this.persistSession(token, res.user);
        } else {
          this.clearSession();
        }
      }),
      map((res) => Boolean(res.success && res.authenticated)),
      catchError((err: HttpErrorResponse) => {
        if (err.status === 401 || err.status === 403) {
          this.clearSession();
        }
        return of(false);
      })
    );
  }

  logout(): void {
    this.clearSession();
    void this.router.navigateByUrl('/login');
  }

  hasAccess(allowedRoles: UserRole[]): boolean {
    const user = this._currentUser();
    if (!user) {
      return false;
    }
    if (allowedRoles.includes(user.rol)) {
      return true;
    }
    // Regla del sistema: el entrenador hereda acceso a rutas de socio
    return user.rol === 'entrenador' && allowedRoles.includes('socio');
  }

  private persistSession(token: string, user: UserSummary): void {
    try {
      localStorage.setItem(TOKEN_STORAGE_KEY, token);
      localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(user));
    } catch {
      // Ignorar errores de almacenamiento en entornos restringidos
    }
    this._currentUser.set(user);
  }

  private clearSession(): void {
    try {
      localStorage.removeItem(TOKEN_STORAGE_KEY);
      localStorage.removeItem(USER_STORAGE_KEY);
    } catch {
      // Ignorar errores de almacenamiento
    }
    this._currentUser.set(null);
  }

  private loadStoredUser(): UserSummary | null {
    try {
      const token = localStorage.getItem(TOKEN_STORAGE_KEY);
      const rawUser = localStorage.getItem(USER_STORAGE_KEY);
      if (!token || !rawUser) {
        return null;
      }
      return JSON.parse(rawUser) as UserSummary;
    } catch {
      return null;
    }
  }
}
