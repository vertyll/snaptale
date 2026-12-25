import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { catchError, map, Observable, of } from 'rxjs';
import { KeycloakPages } from './keycloak-pages';

/** Whether the person set up a second factor, and the credential Keycloak's `delete_credential` removes. */
export interface SecondFactor {
  enabled: boolean;
  credential_id: string | null;
}

/** The signed-in person's account on Keycloak: the password and the second factor, each on Keycloak's own pages. */
@Injectable({ providedIn: 'root' })
export class KeycloakAccount {
  private readonly http = inject(HttpClient);
  private readonly pages = inject(KeycloakPages);

  /** The second factor, or `null` when Keycloak could not be asked, so that neither action is offered. */
  secondFactor(): Observable<SecondFactor | null> {
    return this.http.get<SecondFactor>('/api/me/second-factor').pipe(catchError(() => of(null)));
  }

  changePassword(): void {
    this.pages.openAccount('UPDATE_PASSWORD');
  }

  /** Turns the second factor on when there is none, and off, after Keycloak asks to confirm, when there is one. */
  toggleSecondFactor({ credential_id }: SecondFactor): void {
    this.pages.openAccount(credential_id ? `delete_credential:${credential_id}` : 'CONFIGURE_TOTP');
  }

  /**
   * Keeps the language on the person's account, which Keycloak shows a signed-in person in. A failure is not an error:
   * the language still holds here, and the back end keeps it again before the next account page.
   */
  keepLanguage(language: string): Observable<void> {
    return this.http.put('/api/me/language', { language }).pipe(
      map(() => undefined),
      catchError(() => of(undefined)),
    );
  }
}
