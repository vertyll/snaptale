import { inject, Injectable } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { UiToasts } from '@vertyll/ui/toast';

/** Hands the address of a page on: to the phone's own choice of applications, or to the clipboard. */
@Injectable({ providedIn: 'root' })
export class Share {
  private readonly toasts = inject(UiToasts);
  private readonly translate = inject(TranslateService);

  /**
   * @param path - the page, as the router has it
   * @param title - what it shows, for the application it is handed to
   */
  async page(path: string, title: string): Promise<void> {
    const url = new URL(path, location.origin).href;
    if (matchMedia('(pointer: coarse)').matches && 'share' in navigator) {
      // It fails as well when the person closes the choice, which is no error.
      await navigator.share({ url, title }).catch(() => undefined);
    } else {
      await navigator.clipboard.writeText(url);
      this.toasts.show({ text: this.translate.instant('post.linkCopied'), tone: 'success' });
    }
  }
}
