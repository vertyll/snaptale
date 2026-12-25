import { HttpClient } from '@angular/common/http';
import {
  afterNextRender,
  Component,
  computed,
  effect,
  ElementRef,
  inject,
  input,
  output,
  signal,
  untracked,
  viewChild,
  WritableSignal,
} from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { UiAlert } from '@vertyll/ui/alert';
import { UiButton } from '@vertyll/ui/button';
import { UiField, UiInput } from '@vertyll/ui/field';
import { UiToasts } from '@vertyll/ui/toast';
import { finalize, map, Observable, switchMap } from 'rxjs';
import { Message } from '../core/errors/api-error';
import { IcuPattern } from '../core/i18n/icu-pattern';
import { Language, LanguageChoice, LANGUAGES } from '../core/i18n/language-choice';
import { Failure } from '../shared/failure';
import { Refusal } from '../shared/refusal';
import { Translation } from './translation';

/** What a key says in one language: worded, given back its default, or kept once that default has changed. */
@Component({
  selector: 'app-translation-text',
  imports: [Failure, ReactiveFormsModule, TranslatePipe, UiAlert, UiButton, UiField, UiInput],
  templateUrl: './translation-text.html',
  styleUrl: './translation-text.css',
})
export class TranslationText {
  private readonly http = inject(HttpClient);
  private readonly toasts = inject(UiToasts);
  private readonly translate = inject(TranslateService);
  private readonly choice = inject(LanguageChoice);

  readonly translation = input.required<Translation>();
  readonly language = input.required<Language>();

  /** Whether the language has just been added, so what follows is typing its text. */
  readonly begun = input(false);

  /** The translation as the back end has it once a text was kept. */
  readonly kept = output<Translation>();

  private readonly field = viewChild.required<string, ElementRef<HTMLTextAreaElement>>('field', { read: ElementRef });
  protected readonly form = new FormGroup({ text: new FormControl('', { nonNullable: true }) });
  private readonly typed = toSignal(this.form.controls.text.valueChanges, { initialValue: '' });

  protected readonly saving = signal(false);
  protected readonly confirming = signal(false);
  protected readonly resetting = signal(false);
  protected readonly refusal = new Refusal();
  private readonly tried = signal(false);

  private readonly message = computed(() => this.translation().messages[this.language()]);
  protected readonly default = computed(() => this.translation().defaults[this.language()]);
  protected readonly customized = computed(() => this.translation().customized.includes(this.language()));
  protected readonly changed = computed(() => this.typed() !== this.message());

  /** The default the text was written against, once there is another; it may have been empty. */
  protected readonly previousDefault = computed(() => {
    const text = this.translation().outdated[this.language()];
    return text === undefined ? undefined : { text };
  });

  protected readonly hint = computed(() =>
    this.default()
      ? this.translate.instant('translations.default', { text: this.default() })
      : this.translate.instant('translations.noDefault'),
  );

  protected readonly error = computed(() => {
    const message = (this.tried() ? this.mistakeIn(this.typed()) : undefined) ?? this.refusal.of('text');
    return message && this.translate.instant(message.code, message.args);
  });

  constructor() {
    effect(() => this.show(this.message()));
    afterNextRender(() => {
      if (this.begun()) {
        this.field().nativeElement.focus();
      }
    });
  }

  protected save(): void {
    this.tried.set(true);
    const { text } = this.form.getRawValue();
    if (!this.mistakeIn(text)) {
      this.put(text, this.saving);
    }
  }

  /** The text as it is, not as it is being typed, saved anew is one written against the new default. */
  protected confirm(): void {
    this.put(this.message(), this.confirming);
  }

  protected reset(): void {
    const done = this.default() ? 'translations.resetDone' : 'translations.removed';
    this.keep(this.http.delete<Translation>(this.url()), this.resetting, done);
  }

  private show(text: string): void {
    untracked(() => this.form.setValue({ text }));
  }

  private put(text: string, busy: WritableSignal<boolean>): void {
    this.keep(this.http.put<Translation>(this.url(), { text }), busy, 'translations.saved');
  }

  private url(): string {
    return `/api/admin/translations/${encodeURIComponent(this.translation().key)}/${this.language()}`;
  }

  /** What is wrong with the text, by the rules the back end keeps too, so a text it would refuse is not sent. */
  private mistakeIn(text: string): Message | undefined {
    const language = this.language();
    if (!text.trim()) {
      return { code: 'validation.required' };
    }
    const pattern = IcuPattern.parse(text, language);
    if (!pattern) {
      return { code: 'errors.translation.invalidMessage', args: { language } };
    }
    const forms = pattern.requiredPluralForms();
    if (forms) {
      return { code: 'errors.translation.pluralForms', args: { language, forms } };
    }
    const known = this.knownArguments();
    const unknown = [...pattern.arguments()].filter(name => !known.has(name));
    return unknown.length > 0
      ? { code: 'errors.translation.unknownPlaceholders', args: { language, placeholders: unknown.join(', ') } }
      : undefined;
  }

  /** The code fills in the same arguments whatever the language, so those of every default are known in each. */
  private knownArguments(): Set<string> {
    const { defaults } = this.translation();
    const patterns = LANGUAGES.map(language => IcuPattern.parse(defaults[language], language));
    return new Set(patterns.flatMap(pattern => [...(pattern?.arguments() ?? [])]));
  }

  private keep(change: Observable<Translation>, busy: WritableSignal<boolean>, done: string): void {
    this.refusal.clear();
    busy.set(true);
    change
      .pipe(
        switchMap(translation => this.choice.reload().pipe(map(() => translation))),
        finalize(() => busy.set(false)),
      )
      .subscribe({
        next: translation => {
          this.tried.set(false);
          this.kept.emit(translation);
          this.toasts.show({ text: this.translate.instant(done), tone: 'success' });
        },
        error: (error: unknown) => this.refusal.take(error),
      });
  }
}
