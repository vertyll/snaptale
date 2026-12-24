import { Component, computed, effect, input, untracked } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { UiLoadMore } from '@vertyll/ui/load-more';
import { CursorList } from './cursor-list';

/** The end of a list, which loads its next part as it comes into view; it loads the first part too. */
@Component({
  selector: 'app-more',
  imports: [TranslatePipe, UiLoadMore],
  template: `
    @if (first()) {
      <div role="status" [attr.aria-label]="'common.loading' | translate"><ng-content /></div>
    } @else {
      @let failure = list().failure();
      <ui-load-more
        loadAheadMargin="600px"
        [hasMore]="list().hasMore()"
        [loading]="list().loading()"
        [loadingLabel]="'common.loading' | translate"
        [error]="failure && (failure.code | translate: failure.args)"
        [retryLabel]="'common.retry' | translate"
        (loadMore)="list().loadMore()"
      />
    }
  `,
})
export class More {
  readonly list = input.required<CursorList<{ id: number }>>();

  /** Until there is anything, what is put inside stands for it, such as skeletons. */
  protected readonly first = computed(() => {
    const list = this.list();
    return !list.items().length && list.hasMore() && !list.failure();
  });

  constructor() {
    effect(() => this.handleList(this.list()));
  }

  private handleList(list: CursorList<{ id: number }>): void {
    untracked(() => list.start());
  }
}
