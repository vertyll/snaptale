import { Component, inject, input } from '@angular/core';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { UiPaginator } from '@vertyll/ui/pagination';
import { PAGE_SIZES, PageQuery } from './page-query';

/** The library's paginator in SnapTale's words. */
@Component({
  selector: 'app-paginator',
  imports: [TranslatePipe, UiPaginator],
  templateUrl: './paginator.html',
})
export class Paginator {
  private readonly translate = inject(TranslateService);

  readonly paging = input.required<PageQuery>();
  readonly total = input.required<number>();

  protected readonly sizes = PAGE_SIZES;
  protected readonly totalText = (total: number): string =>
    this.translate.instant('pagination.total', { total }) as string;
}
