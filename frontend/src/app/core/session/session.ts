import { HttpClient } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { map, Observable, tap } from 'rxjs';
import { KeycloakPages } from '../keycloak';

export interface Me {
  id: number;
  name: string;
  email: string;
  bio: string | null;
  avatar_url: string | null;
  email_verified: boolean;
}

/** Who is signed in. The session itself is the back end's; the browser holds only its cookie. */
@Injectable({ providedIn: 'root' })
export class Session {
  private readonly http = inject(HttpClient);
  private readonly pages = inject(KeycloakPages);
  private readonly state = signal<Me | null>(null);
  private readonly mayAdminister = signal(false);

  readonly me = this.state.asReadonly();
  readonly signedIn = computed(() => this.state() !== null);

  /** Whether the person may word the texts of SnapTale. */
  readonly administrator = this.mayAdminister.asReadonly();

  load(): Observable<Me | null> {
    return this.http.get<{ user: Me | null; administrator: boolean }>('/api/me').pipe(
      tap(({ user, administrator }) => {
        this.state.set(user);
        this.mayAdminister.set(administrator);
      }),
      map(({ user }) => user),
    );
  }

  /** Sends the person to sign in, and back to the page they are on. */
  signIn(): void {
    this.pages.signIn();
  }

  /** Does what needs a session, or sends the person to sign in. */
  whenSignedIn(action: () => void): void {
    if (this.signedIn()) {
      action();
    } else {
      this.signIn();
    }
  }

  signOut(): Observable<void> {
    return this.http
      .post<{ logout_url: string }>('/api/auth/logout', {})
      .pipe(map(({ logout_url }) => this.pages.leaveFor(logout_url)));
  }
}
