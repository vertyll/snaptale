import { Component, effect, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { UiButton } from '@vertyll/ui/button';
import { UiEmptyState } from '@vertyll/ui/empty-state';
import { PageTitle } from '../core/page-title';

const PAGE = 'error.notFound';

/** Says that there is nothing at this address, and leads back to the first page. */
@Component({
  selector: 'app-not-found',
  imports: [RouterLink, TranslatePipe, UiButton, UiEmptyState],
  template: `
    <ui-empty-state [level]="1" [heading]="heading() | translate">
      <p>{{ 'error.notFoundDetail' | translate }}</p>
      <a uiButton routerLink="/">{{ 'error.home' | translate }}</a>
    </ui-empty-state>
  `,
})
export class NotFound {
  private readonly title = inject(PageTitle);
  private readonly translate = inject(TranslateService);

  /** What is missing, as a key of the catalogue. The router, binding a route's inputs, gives `undefined` for none. */
  readonly heading = input(PAGE, { transform: (key: string | undefined) => key ?? PAGE });

  constructor() {
    effect(() => this.nameThePage());
  }

  private nameThePage(): void {
    this.title.show(this.translate.instant(this.heading()));
  }
}
