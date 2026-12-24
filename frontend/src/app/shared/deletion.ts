import { inject, Injectable } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { UiDialogs } from '@vertyll/ui/dialog';

/** Asks the person before something of theirs is deleted for good. */
@Injectable({ providedIn: 'root' })
export class Deletion {
  private readonly dialogs = inject(UiDialogs);
  private readonly translate = inject(TranslateService);

  /**
   * @param heading - what is to be deleted, as a key of the catalogue
   * @param text - the question, as a key of the catalogue
   */
  confirm(heading: string, text: string): Promise<boolean> {
    return this.dialogs.confirm({
      heading: this.translate.instant(heading),
      text: this.translate.instant(text),
      confirmLabel: this.translate.instant('common.delete'),
      cancelLabel: this.translate.instant('common.cancel'),
      tone: 'danger',
    });
  }
}
