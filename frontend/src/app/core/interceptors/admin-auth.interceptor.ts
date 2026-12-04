import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AdminAuthService } from '../services/admin-auth.service';

export const adminAuthInterceptor: HttpInterceptorFn = (req, next) => {
  const isAdminEndpoint = req.url.includes('/api/admin');
  if (!isAdminEndpoint) {
    return next(req);
  }

  const authService = inject(AdminAuthService);
  const router = inject(Router);

  const jaPossuiAuth = req.headers.has('Authorization');
  const authHeader = authService.getAuthorizationHeader();

  const requestAutenticada =
    !jaPossuiAuth && authHeader
      ? req.clone({
          setHeaders: {
            Authorization: authHeader,
          },
        })
      : req;

  return next(requestAutenticada).pipe(
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse && error.status === 401 && !jaPossuiAuth) {
        authService.limparSessao();
        if (!router.url.startsWith('/admin/login')) {
          void router.navigate(['/admin/login'], {
            queryParams: { returnUrl: router.url },
          });
        }
      }
      return throwError(() => error);
    })
  );
};
