import { computed, inject, type Provider, type Signal } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import {
  provideUiDialogTexts,
  provideUiExpandableTextTexts,
  provideUiFilterBarTexts,
  provideUiLoadingTexts,
  provideUiLoadMoreTexts,
  provideUiPaginatorTexts,
  provideUiPreviewTexts,
} from '@vertyll/ui/texts';

type Translate = (key: string, params?: Record<string, unknown>) => string;

/** Texts that follow the language: they are read anew once its translations change. */
function translated<T>(read: (translate: Translate) => T): () => Signal<T> {
  return () => {
    const service = inject(TranslateService);
    return computed(() => read((key, params) => service.instant(key, params)));
  };
}

/** The texts of the library's components that are the same wherever they stand. */
export const uiTexts: Provider[] = [
  provideUiDialogTexts(translated(translate => ({ closeLabel: translate('common.close') }))),
  provideUiExpandableTextTexts(
    translated(translate => ({ moreLabel: translate('post.more'), lessLabel: translate('post.less') })),
  ),
  provideUiFilterBarTexts(
    translated(translate => ({
      filtersLabel: translate('common.filters.label'),
      clearAllLabel: translate('common.filters.clear'),
      doneLabel: translate('common.filters.show'),
      removeText: (filter: string) => translate('common.filters.remove', { filter }),
    })),
  ),
  provideUiLoadingTexts(translated(translate => ({ label: translate('common.loading') }))),
  provideUiLoadMoreTexts(
    translated(translate => ({ loadingLabel: translate('common.loading'), retryLabel: translate('common.retry') })),
  ),
  provideUiPaginatorTexts(
    translated(translate => ({
      firstLabel: translate('pagination.first'),
      previousLabel: translate('pagination.previous'),
      nextLabel: translate('pagination.next'),
      lastLabel: translate('pagination.last'),
      pageSizeLabel: translate('pagination.pageSize'),
      pageText: (page: number, pageCount: number) => translate('pagination.page', { page, pages: pageCount }),
    })),
  ),
  provideUiPreviewTexts(
    translated(translate => ({
      previousLabel: translate('picture.previous'),
      nextLabel: translate('picture.next'),
      zoomInLabel: translate('picture.larger'),
      zoomOutLabel: translate('picture.smaller'),
      positionText: (place: number, count: number) => `${place}/${count}`,
      noPreviewText: translate('picture.unavailable'),
      spaceKeyLabel: translate('picture.space'),
      spaceKeyText: (held: boolean) => translate(held ? 'picture.drag' : 'picture.hold'),
    })),
  ),
];
