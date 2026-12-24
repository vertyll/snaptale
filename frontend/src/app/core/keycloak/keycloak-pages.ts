import { DOCUMENT } from '@angular/common';
import { inject, Injectable } from '@angular/core';
import { Router } from '@angular/router';

const SIGN_IN = '/oauth2/authorization/keycloak';

/**
 * A page Keycloak shows to a signed-in person before returning: changing the password, setting up the second factor, or
 * removing a credential named by its id, which Keycloak asks to confirm.
 */
export type AccountAction = 'UPDATE_PASSWORD' | 'CONFIGURE_TOTP' | `delete_credential:${string}`;

/** Keycloak's pages, reached through the back end's sign-in, which brings the person back to where they were. */
@Injectable({ providedIn: 'root' })
export class KeycloakPages {
  private readonly document = inject(DOCUMENT);
  private readonly router = inject(Router);

  signIn(returnTo = this.router.url): void {
    this.open(new URLSearchParams({ return_to: returnTo }));
  }

  openAccount(action: AccountAction): void {
    this.open(new URLSearchParams({ return_to: this.router.url, kc_action: action }));
  }

  /** Leaves SnapTale for another address, such as the end of Keycloak's session. */
  leaveFor(address: string): void {
    this.document.location.assign(address);
  }

  private open(query: URLSearchParams): void {
    this.leaveFor(`${SIGN_IN}?${query}`);
  }
}
