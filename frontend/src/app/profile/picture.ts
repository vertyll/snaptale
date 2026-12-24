import { DIALOG_DATA } from '@angular/cdk/dialog';
import { Component, inject } from '@angular/core';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { UiDialog } from '@vertyll/ui/dialog';
import { UiPreview, UiPreviewFile } from '@vertyll/ui/preview';

/** A person's picture as large as it is kept, to be made larger still. */
@Component({
  selector: 'app-picture',
  imports: [TranslatePipe, UiDialog, UiPreview],
  templateUrl: './picture.html',
})
export class Picture {
  private readonly translate = inject(TranslateService);

  protected readonly files = [inject<UiPreviewFile>(DIALOG_DATA)];
  protected readonly positionText = (place: number, count: number) => `${place}/${count}`;
  protected readonly spaceKeyText = (held: boolean): string =>
    this.translate.instant(held ? 'picture.drag' : 'picture.hold');
}
