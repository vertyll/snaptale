import { Component } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { UiSkeleton } from '@vertyll/ui/skeleton';

/** Stands where a table will be, the first time it loads; later the rows shown stay until the new ones come. */
@Component({
  selector: 'app-rows-skeleton',
  imports: [TranslatePipe, UiSkeleton],
  template: `
    <div class="frame" role="status" [attr.aria-label]="'common.loading' | translate">
      @for (row of rows; track row) {
        <div class="row"><ui-skeleton /><ui-skeleton /><ui-skeleton /></div>
      }
    </div>
  `,
  styleUrl: './rows-skeleton.css',
})
export class RowsSkeleton {
  protected readonly rows = [1, 2, 3, 4, 5, 6, 7];
}
