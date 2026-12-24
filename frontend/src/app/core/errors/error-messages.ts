import { inject, Injectable } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { UiToasts } from '@vertyll/ui/toast';
import { messageOf } from './api-error';

const SHOWN_FOR = 8_000;

/** Says in a corner of the page that something the person did has failed. */
@Injectable({ providedIn: 'root' })
export class ErrorMessages {
  private readonly toasts = inject(UiToasts);
  private readonly translate = inject(TranslateService);

  show(error: unknown): void {
    const { code, args } = messageOf(error);
    const text: string = this.translate.instant(code, args);
    if (!this.toasts.shown().some(toast => toast.text === text)) {
      this.toasts.show({ text, tone: 'danger', duration: SHOWN_FOR });
    }
  }
}
