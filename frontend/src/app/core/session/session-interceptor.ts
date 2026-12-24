import { HttpErrorResponse, HttpInterceptorFn, HttpStatusCode } from '@angular/common/http';
import { inject } from '@angular/core';
import { tap } from 'rxjs';
import { KeycloakPages } from '../keycloak';

/** A session that ended while SnapTale was open: sign in again, and come back to this page. */
export const sessionInterceptor: HttpInterceptorFn = (request, next) => {
  const pages = inject(KeycloakPages);
  return next(request).pipe(
    tap({
      error: (error: unknown) => {
        if (error instanceof HttpErrorResponse && error.status === HttpStatusCode.Unauthorized) {
          pages.signIn();
        }
      },
    }),
  );
};
