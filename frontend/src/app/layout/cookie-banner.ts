import { Component, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { UiButton } from '@vertyll/ui/button';
import { UiLink } from '@vertyll/ui/typography';
import { readCookie, writeCookie } from '../core/cookies';

const ACCEPTED_COOKIE = 'cookies_accepted';

@Component({
  selector: 'app-cookie-banner',
  imports: [RouterLink, TranslatePipe, UiButton, UiLink],
  templateUrl: './cookie-banner.html',
  styleUrl: './cookie-banner.css',
})
export class CookieBanner {
  protected readonly shown = signal(readCookie(ACCEPTED_COOKIE) === null);

  protected accept(): void {
    writeCookie(ACCEPTED_COOKIE, 'true');
    this.shown.set(false);
  }
}
