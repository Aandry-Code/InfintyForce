import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthService } from '../services/auth.service';

export const jwtInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  const isApiRequest = req.url.startsWith(environment.apiUrl);
  const isLoginRequest = req.url.endsWith('/auth/login');

  let outgoingReq = req;
  if (isApiRequest && !isLoginRequest) {
    const token = authService.getToken();
    if (token) {
      outgoingReq = req.clone({
        setHeaders: {
          Authorization: `Bearer ${token}`,
        },
      });
    }
  }

  return next(outgoingReq).pipe(
    catchError((error: HttpErrorResponse) => {
      if (!isLoginRequest) {
        if (error.status === 401) {
          authService.logout();
        } else if (error.status === 403) {
          void router.navigateByUrl(authService.getDashboardRoute());
        }
      }
      return throwError(() => error);
    })
  );
};
