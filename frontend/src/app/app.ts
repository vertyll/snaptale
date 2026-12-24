import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { UiToaster } from '@vertyll/ui/toast';
import { CookieBanner } from './layout/cookie-banner';

@Component({
  selector: 'app-root',
  imports: [CookieBanner, RouterOutlet, TranslatePipe, UiToaster],
  template: `
    <router-outlet />
    <app-cookie-banner />
    <ui-toaster [dismissLabel]="'common.close' | translate" />
  `,
})
export class App {}
