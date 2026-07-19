import {
  HttpErrorResponse,
  HttpInterceptorFn
} from '@angular/common/http';

import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

/**
 * Ajoute automatiquement le JWT aux requêtes destinées
 * à l'API Spring Boot.
 */
export const authInterceptor: HttpInterceptorFn = (
  request,
  next
) => {

  const router = inject(Router);

  const token = localStorage.getItem(
    'bibliotheque_token'
  );

  const isBackendRequest =
    request.url.startsWith(
      'http://localhost:8080/api'
    );

  const isAuthenticationRequest =
    request.url.includes('/api/auth/login') ||
    request.url.includes('/api/auth/register');

  let securedRequest = request;

  if (
    token &&
    isBackendRequest &&
    !isAuthenticationRequest
  ) {
    securedRequest = request.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });
  }

  return next(securedRequest).pipe(
    catchError((error: HttpErrorResponse) => {

      /*
       * Un 401 indique généralement que le jeton est absent,
       * invalide ou expiré.
       */
      if (
        error.status === 401 &&
        !isAuthenticationRequest
      ) {
        localStorage.removeItem(
          'bibliotheque_token'
        );

        localStorage.removeItem(
          'bibliotheque_username'
        );

        localStorage.removeItem(
          'bibliotheque_role'
        );

        void router.navigate(['/login']);
      }

      return throwError(() => error);
    })
  );
};
