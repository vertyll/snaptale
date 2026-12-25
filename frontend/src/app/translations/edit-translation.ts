import { DIALOG_DATA, DialogRef } from '@angular/cdk/dialog';
import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { UiButton } from '@vertyll/ui/button';
import { UiDialog } from '@vertyll/ui/dialog';
import { UiField, UiInput } from '@vertyll/ui/field';
import { UiToasts } from '@vertyll/ui/toast';
import { finalize, Observable, switchMap } from 'rxjs';
import { Message } from '../core/errors/api-error';
import { IcuPattern } from '../core/i18n/icu-pattern';
import { Language, LanguageChoice } from '../core/i18n/language-choice';
import { Failure } from '../shared/failure';
import { Refusal } from '../shared/refusal';
import { LocalizedText, Translation } from './translation';

const EXAMPLES: Record<Language, string> = {
  pl: '{count, plural, one {# zadanie} few {# zadania} many {# zadań} other {# zadania}}',
  en: '{count, plural, one {# item} other {# items}}',
};

/** Words one text in both languages, or gives it back its default; closes with `true` once it is kept. */
@Component({
  selector: 'app-edit-translation',
  imports: [Failure, ReactiveFormsModule, TranslatePipe, UiButton, UiDialog, UiField, UiInput],
  templateUrl: './edit-translation.html',
  styleUrl: './edit-translation.css',
})
export class EditTranslation {
  private readonly http = inject(HttpClient);
  private readonly toasts = inject(UiToasts);
  private readonly translate = inject(TranslateService);
  private readonly language = inject(LanguageChoice);

  protected readonly dialog = inject<DialogRef<boolean>>(DialogRef);
  protected readonly translation = inject<Translation>(DIALOG_DATA);
  protected readonly example = EXAMPLES[this.language.current()];
  protected readonly languages = [
    { code: 'pl', label: 'translations.polish' },
    { code: 'en', label: 'translations.english' },
  ] as const;

  protected readonly saving = signal(false);
  protected readonly resetting = signal(false);
  protected readonly refusal = new Refusal();
  private readonly tried = signal(false);

  protected readonly form = new FormGroup({
    pl: new FormControl(this.translation.messages.pl, { nonNullable: true, validators: Validators.required }),
    en: new FormControl(this.translation.messages.en, { nonNullable: true, validators: Validators.required }),
  });

  private readonly url = `/api/admin/translations/${encodeURIComponent(this.translation.key)}`;

  protected errorOf(language: keyof LocalizedText): string | undefined {
    if (!this.tried()) {
      return undefined;
    }
    const message = this.mistakeIn(language) ?? this.refusal.of(`messages.${language}`);
    return message && this.translate.instant(message.code, message.args);
  }

  protected save(): void {
    this.tried.set(true);
    if (this.languages.every(({ code }) => !this.mistakeIn(code))) {
      this.saving.set(true);
      this.keep(this.http.put(this.url, { messages: this.form.getRawValue() }), 'translations.saved');
    }
  }

  protected reset(): void {
    this.resetting.set(true);
    this.keep(this.http.delete(`${this.url}/customization`), 'translations.resetDone');
  }

  /** What is wrong with the text, by the rules the back end keeps too, so a text it would refuse is not sent. */
  private mistakeIn(language: keyof LocalizedText): Message | undefined {
    const { value, invalid } = this.form.controls[language];
    if (invalid || !value.trim()) {
      return { code: 'validation.required' };
    }
    const pattern = IcuPattern.parse(value, language);
    if (!pattern) {
      return { code: 'errors.translation.invalidMessage', args: { language } };
    }
    const forms = pattern.requiredPluralForms();
    if (forms) {
      return { code: 'errors.translation.pluralForms', args: { language, forms } };
    }
    const known = IcuPattern.parse(this.translation.defaults[language], language)?.arguments() ?? new Set<string>();
    const unknown = [...pattern.arguments()].filter(name => !known.has(name));
    return unknown.length > 0
      ? { code: 'errors.translation.unknownPlaceholders', args: { language, placeholders: unknown.join(', ') } }
      : undefined;
  }

  private keep(change: Observable<unknown>, done: string): void {
    this.refusal.clear();
    change
      .pipe(
        switchMap(() => this.language.reload()),
        finalize(() => {
          this.saving.set(false);
          this.resetting.set(false);
        }),
      )
      .subscribe({
        next: () => {
          this.dialog.close(true);
          this.toasts.show({ text: this.translate.instant(done), tone: 'success' });
        },
        error: (error: unknown) => this.refusal.take(error),
      });
  }
}
