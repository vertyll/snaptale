import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { UiButton } from '@vertyll/ui/button';
import { UiEmptyState } from '@vertyll/ui/empty-state';

/** Says that only an administrator may open this page, and leads back to the first one. */
@Component({
  selector: 'app-forbidden',
  imports: [RouterLink, TranslatePipe, UiButton, UiEmptyState],
  template: `
    <ui-empty-state [level]="1" [heading]="'error.forbidden' | translate">
      <p>{{ 'error.forbiddenDetail' | translate }}</p>
      <a uiButton routerLink="/">{{ 'error.home' | translate }}</a>
    </ui-empty-state>
  `,
})
export class Forbidden {}
