import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { NgIcon, provideIcons } from '@ng-icons/core';
import {
  heroArrowRightOnRectangle,
  heroLanguage,
  heroLockClosed,
  heroShieldCheck,
  heroShieldExclamation,
  heroUserCircle,
} from '@ng-icons/heroicons/outline';
import { TranslatePipe } from '@ngx-translate/core';
import { UiAvatar } from '@vertyll/ui/avatar';
import { UiMenu, UiMenuItem, UiMenuTrigger } from '@vertyll/ui/menu';
import { UiTopBarAction } from '@vertyll/ui/top-bar';
import { ErrorMessages } from '../core/errors/error-messages';
import { KeycloakAccount, SecondFactor } from '../core/keycloak';
import { Session } from '../core/session/session';

/**
 * The signed-in person: their profile, the texts for an administrator, the password and the second factor on Keycloak's
 * pages, and the way out.
 */
@Component({
  selector: 'app-account-menu',
  imports: [NgIcon, RouterLink, TranslatePipe, UiAvatar, UiMenu, UiMenuItem, UiMenuTrigger, UiTopBarAction],
  viewProviders: [
    provideIcons({
      heroArrowRightOnRectangle,
      heroLanguage,
      heroLockClosed,
      heroShieldCheck,
      heroShieldExclamation,
      heroUserCircle,
    }),
  ],
  templateUrl: './account-menu.html',
  styleUrl: './account-menu.css',
})
export class AccountMenu {
  private readonly session = inject(Session);
  private readonly errors = inject(ErrorMessages);

  protected readonly account = inject(KeycloakAccount);
  protected readonly me = this.session.me;
  protected readonly administrator = this.session.administrator;
  protected readonly secondFactor = signal<SecondFactor | null>(null);

  constructor() {
    // Asked for ahead, so that the menu does not grow while it is open.
    this.account.secondFactor().subscribe(factor => this.secondFactor.set(factor));
  }

  protected signOut(): void {
    this.session.signOut().subscribe({ error: (error: unknown) => this.errors.show(error) });
  }
}
