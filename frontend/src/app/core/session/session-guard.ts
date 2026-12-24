import { inject } from '@angular/core';
import { CanActivateFn } from '@angular/router';
import { KeycloakPages } from '../keycloak';
import { Session } from './session';

/** A page that needs a session sends a signed-out person to sign in, and back to that page after. */
export const sessionGuard: CanActivateFn = (_route, state) => {
  const signedIn = inject(Session).signedIn();
  if (!signedIn) {
    inject(KeycloakPages).signIn(state.url);
  }
  return signedIn;
};
