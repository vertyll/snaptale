import { inject } from '@angular/core';
import { CanActivateFn, RedirectCommand, Router } from '@angular/router';
import { Session } from './session';
import { sessionGuard } from './session-guard';

/** A page only for an administrator; anyone else signed in is told so at the same address. */
export const administratorGuard: CanActivateFn = (route, state) => {
  if (inject(Session).signedIn() && !inject(Session).administrator()) {
    return new RedirectCommand(inject(Router).parseUrl('/forbidden'), { skipLocationChange: true });
  }
  return sessionGuard(route, state);
};
