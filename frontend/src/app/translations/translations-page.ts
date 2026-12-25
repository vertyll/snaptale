import { HttpClient, httpResource } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { NgIcon, provideIcons } from '@ng-icons/core';
import {
  heroArrowDownTray,
  heroArrowUpTray,
  heroEllipsisVertical,
  heroLockClosed,
  heroPencilSquare,
} from '@ng-icons/heroicons/outline';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { UiBadge } from '@vertyll/ui/badge';
import { UiButton } from '@vertyll/ui/button';
import { UiCheckbox } from '@vertyll/ui/choice';
import { UiDialogs } from '@vertyll/ui/dialog';
import { UiEmptyState } from '@vertyll/ui/empty-state';
import { UiFilter, UiFilterBar } from '@vertyll/ui/filter';
import { UiPageHeader } from '@vertyll/ui/layout';
import { UiLoading } from '@vertyll/ui/loading';
import { UiMenu, UiMenuItem, UiMenuTrigger } from '@vertyll/ui/menu';
import { queryListSignal, querySignal } from '@vertyll/ui/router';
import { UiScrollArea } from '@vertyll/ui/scroll-area';
import {
  rowSelection,
  UiTable,
  UiTableActions,
  UiTableBar,
  UiTableCell,
  UiTableRow,
  UiTableSticky,
} from '@vertyll/ui/table';
import { UiToasts } from '@vertyll/ui/toast';
import { UiTooltip } from '@vertyll/ui/tooltip';
import { finalize, firstValueFrom } from 'rxjs';
import { ErrorMessages } from '../core/errors/error-messages';
import { LanguageChoice, LANGUAGES } from '../core/i18n/language-choice';
import { entriesOf } from '../shared/entries-of';
import { latest } from '../shared/latest';
import { LoadFailure } from '../shared/load-failure';
import { pageQuery } from '../shared/page-query';
import { Paginator } from '../shared/paginator';
import { RowsSkeleton } from '../shared/rows-skeleton';
import { SearchField } from '../shared/search-field';
import { EditTranslation } from './edit-translation';
import { RejectedImport } from './rejected-import';
import {
  CHANGED,
  isCustomized,
  matching,
  MISSING,
  OUTDATED,
  rejectionsOf,
  SHOWN,
  Translation,
  TranslationImportResult,
} from './translation';

const TRANSLATIONS = '/api/admin/translations';

/** The texts of the application, which an administrator may word differently unless they are locked. */
@Component({
  selector: 'app-translations-page',
  imports: [
    LoadFailure,
    NgIcon,
    Paginator,
    RowsSkeleton,
    SearchField,
    TranslatePipe,
    UiBadge,
    UiButton,
    UiCheckbox,
    UiEmptyState,
    UiFilter,
    UiFilterBar,
    UiLoading,
    UiMenu,
    UiMenuItem,
    UiMenuTrigger,
    UiPageHeader,
    UiScrollArea,
    UiTable,
    UiTableActions,
    UiTableBar,
    UiTableCell,
    UiTableRow,
    UiTableSticky,
    UiTooltip,
  ],
  viewProviders: [
    provideIcons({ heroArrowDownTray, heroArrowUpTray, heroEllipsisVertical, heroLockClosed, heroPencilSquare }),
  ],
  templateUrl: './translations-page.html',
  styleUrl: './translations-page.css',
})
export class TranslationsPage {
  private readonly http = inject(HttpClient);
  private readonly dialogs = inject(UiDialogs);
  private readonly toasts = inject(UiToasts);
  private readonly errors = inject(ErrorMessages);
  private readonly language = inject(LanguageChoice);
  private readonly translate = inject(TranslateService);

  protected readonly languages = LANGUAGES;
  protected readonly find = querySignal('find', { replaceUrl: true });
  protected readonly show = queryListSignal('show', { isValid: value => SHOWN.includes(value) });
  protected readonly paging = pageQuery();
  protected readonly showOptions = computed(() => [
    { value: CHANGED, label: this.translate.instant('translations.customized') as string },
    { value: MISSING, label: this.translate.instant('translations.missing') as string },
    { value: OUTDATED, label: this.translate.instant('translations.outdated') as string },
  ]);

  /** All at once: the catalogue is bounded by the code, and the page searches it in both languages as one types. */
  protected readonly resource = httpResource<Translation[]>(() => TRANSLATIONS, { parse: entriesOf });
  private readonly all = latest(this.resource);
  protected readonly found = computed(() => {
    const all = this.all();
    return all && matching(all, this.find(), this.show()[0]);
  });
  protected readonly rows = computed(() => {
    const [found = [], size] = [this.found(), this.paging.size()];
    const page = Math.min(this.paging.page(), Math.max(1, Math.ceil(found.length / size)));
    return found.slice((page - 1) * size, page * size);
  });

  /** Only a changed text has a default to go back to. */
  protected readonly changed = computed(() =>
    this.rows()
      .filter(isCustomized)
      .map(({ key }) => key),
  );
  protected readonly isCustomized = isCustomized;
  protected readonly selection = rowSelection(this.changed);

  protected readonly exportUrl = `${TRANSLATIONS}/export`;
  protected readonly spreadsheets = '.xlsx,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet';
  protected readonly importing = signal(false);

  protected search(text: string): void {
    if (text !== this.find()) {
      this.find.set(text);
      this.paging.set(1);
    }
  }

  protected choose(show: readonly string[]): void {
    this.show.set(show);
    this.paging.set(1);
  }

  protected edit(translation: Translation): void {
    // Each language is saved while the dialog is open, and it can be closed in many ways.
    this.dialogs
      .open(EditTranslation, { data: translation, width: '40rem' })
      .closed.subscribe(() => this.resource.reload());
  }

  /** Takes the texts from a spreadsheet; the back end keeps all of it or, when anything in it is wrong, nothing. */
  protected import(input: HTMLInputElement): void {
    const file = input.files?.[0];
    if (!file) {
      return;
    }
    const body = new FormData();
    body.append('file', file);
    // Emptied, so that the same file can be chosen again once it was corrected.
    input.value = '';
    this.importing.set(true);
    this.http
      .post<TranslationImportResult>(`${TRANSLATIONS}/imports`, body)
      .pipe(finalize(() => this.importing.set(false)))
      .subscribe({
        next: ({ updated, unchanged }) => {
          const text = this.translate.instant('translations.spreadsheet.summary', { updated, unchanged });
          this.toasts.show({ text, tone: 'success' });
          this.language.reload().subscribe();
          this.resource.reload();
        },
        error: (error: unknown) => {
          const rejections = rejectionsOf(error);
          if (rejections.length > 0) {
            this.dialogs.open(RejectedImport, { data: rejections, width: '64rem' });
          } else {
            this.errors.show(error);
          }
        },
      });
  }

  /** Asks once, then gives the chosen texts back their defaults, one after another up to the first refusal. */
  protected async restoreChosen(): Promise<void> {
    const chosen = this.rows().filter(({ key }) => this.selection.ids().has(key));
    const confirmed = await this.dialogs.confirm({
      heading: this.translate.instant('translations.resetChosen.title'),
      text: this.translate.instant('translations.resetChosen.confirm', { count: chosen.length }),
      confirmLabel: this.translate.instant('translations.reset'),
      cancelLabel: this.translate.instant('common.cancel'),
    });
    if (!confirmed) {
      return;
    }
    try {
      for (const { key, translations } of chosen) {
        for (const { language } of translations.filter(({ customized }) => customized)) {
          await firstValueFrom(this.http.delete(`${TRANSLATIONS}/${encodeURIComponent(key)}/${language}`));
        }
      }
      this.toasts.show({ text: this.translate.instant('translations.resetChosen.done'), tone: 'success' });
    } catch (error) {
      this.errors.show(error);
    }
    // Those before a refusal are back at their defaults too.
    this.language.reload().subscribe();
    this.resource.reload();
  }
}
