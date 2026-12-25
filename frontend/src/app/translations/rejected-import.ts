import { DIALOG_DATA, DialogRef } from '@angular/cdk/dialog';
import { Component, inject } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { UiButton } from '@vertyll/ui/button';
import { UiDialog } from '@vertyll/ui/dialog';
import { UiScrollArea } from '@vertyll/ui/scroll-area';
import { UiTable, UiTableCell } from '@vertyll/ui/table';
import { RejectedTranslation } from './translation';

/** Everything that is wrong with a refused spreadsheet, so that it is corrected once. */
@Component({
  selector: 'app-rejected-import',
  imports: [TranslatePipe, UiButton, UiDialog, UiScrollArea, UiTable, UiTableCell],
  templateUrl: './rejected-import.html',
  styleUrl: './rejected-import.css',
})
export class RejectedImport {
  protected readonly dialog = inject<DialogRef<void>>(DialogRef);
  protected readonly rejections = inject<readonly RejectedTranslation[]>(DIALOG_DATA);
}
