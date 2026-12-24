import { computed, inject, type Provider, type Signal } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import {
  provideUiDialogTexts,
  provideUiExpandableTextTexts,
  provideUiLoadMoreTexts,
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
  provideUiLoadMoreTexts(
    translated(translate => ({ loadingLabel: translate('common.loading'), retryLabel: translate('common.retry') })),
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
