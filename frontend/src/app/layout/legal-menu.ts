import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { heroInformationCircle } from '@ng-icons/heroicons/outline';
import { TranslatePipe } from '@ngx-translate/core';
import { UiMenu, UiMenuItem, UiMenuTrigger } from '@vertyll/ui/menu';
import { UiTopBarAction } from '@vertyll/ui/top-bar';

/** The legal pages, where there is no side bar to hold them. */
@Component({
  selector: 'app-legal-menu',
  imports: [NgIcon, RouterLink, TranslatePipe, UiMenu, UiMenuItem, UiMenuTrigger, UiTopBarAction],
  viewProviders: [provideIcons({ heroInformationCircle })],
  template: `
    <button uiTopBarAction type="button" [attr.aria-label]="'nav.legal' | translate" [uiMenuTrigger]="menu">
      <ng-icon name="heroInformationCircle" size="20" />
    </button>
    <ng-template #menu>
      <ui-menu>
        <a uiMenuItem routerLink="/terms">{{ 'legal.terms.title' | translate }}</a>
        <a uiMenuItem routerLink="/privacy">{{ 'legal.privacy.title' | translate }}</a>
      </ui-menu>
    </ng-template>
  `,
})
export class LegalMenu {}
