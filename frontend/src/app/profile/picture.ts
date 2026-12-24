import { DIALOG_DATA } from '@angular/cdk/dialog';
import { Component, inject } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { UiDialog } from '@vertyll/ui/dialog';
import { UiPreview, UiPreviewFile } from '@vertyll/ui/preview';

/** A person's picture as large as it is kept, to be made larger still. */
@Component({
  selector: 'app-picture',
  imports: [TranslatePipe, UiDialog, UiPreview],
  templateUrl: './picture.html',
})
export class Picture {
  protected readonly files = [inject<UiPreviewFile>(DIALOG_DATA)];
}
