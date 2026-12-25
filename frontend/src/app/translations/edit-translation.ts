import { DIALOG_DATA, DialogRef } from '@angular/cdk/dialog';
import { Component, computed, inject, signal } from '@angular/core';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { heroPlus } from '@ng-icons/heroicons/outline';
import { TranslatePipe } from '@ngx-translate/core';
import { UiButton } from '@vertyll/ui/button';
import { UiDialog } from '@vertyll/ui/dialog';
import { UiMenu, UiMenuItem, UiMenuTrigger } from '@vertyll/ui/menu';
import { Language, LanguageChoice, LANGUAGES } from '../core/i18n/language-choice';
import { Translation } from './translation';
import { TranslationText } from './translation-text';

const EXAMPLES: Record<Language, string> = {
  pl: '{count, plural, one {# zadanie} few {# zadania} many {# zadań} other {# zadania}}',
  en: '{count, plural, one {# item} other {# items}}',
};

/** The texts of one key, a language after another; one that has none yet is added from those SnapTale is shown in. */
@Component({
  selector: 'app-edit-translation',
  imports: [NgIcon, TranslatePipe, TranslationText, UiButton, UiDialog, UiMenu, UiMenuItem, UiMenuTrigger],
  viewProviders: [provideIcons({ heroPlus })],
  templateUrl: './edit-translation.html',
  styleUrl: './edit-translation.css',
})
export class EditTranslation {
  protected readonly dialog = inject(DialogRef);
  protected readonly example = EXAMPLES[inject(LanguageChoice).current()];

  protected readonly translation = signal(inject<Translation>(DIALOG_DATA));
  protected readonly begun = signal<readonly Language[]>([]);

  protected readonly shown = computed(() => LANGUAGES.filter(language => this.isShown(language)));
  protected readonly missing = computed(() => LANGUAGES.filter(language => !this.isShown(language)));

  protected begin(language: Language): void {
    this.begun.update(begun => [...begun, language]);
  }

  protected keep(language: Language, translation: Translation): void {
    this.begun.update(begun => begun.filter(other => other !== language));
    this.translation.set(translation);
  }

  private isShown(language: Language): boolean {
    return (
      this.translation().translations.some(each => each.language === language && each.text !== '') ||
      this.begun().includes(language)
    );
  }
}
