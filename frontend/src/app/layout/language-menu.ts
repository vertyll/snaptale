import { Component, inject } from '@angular/core';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { heroGlobeAlt } from '@ng-icons/heroicons/outline';
import { TranslatePipe } from '@ngx-translate/core';
import { UiMenu, UiMenuItem, UiMenuTrigger } from '@vertyll/ui/menu';
import { UiTooltip } from '@vertyll/ui/tooltip';
import { UiTopBarAction } from '@vertyll/ui/top-bar';
import { ErrorMessages } from '../core/errors/error-messages';
import { Language, LanguageChoice, LANGUAGES } from '../core/i18n/language-choice';

/** The language SnapTale is shown in. */
@Component({
  selector: 'app-language-menu',
  imports: [NgIcon, TranslatePipe, UiMenu, UiMenuItem, UiMenuTrigger, UiTooltip, UiTopBarAction],
  viewProviders: [provideIcons({ heroGlobeAlt })],
  templateUrl: './language-menu.html',
})
export class LanguageMenu {
  private readonly errors = inject(ErrorMessages);
  protected readonly choice = inject(LanguageChoice);
  protected readonly languages = LANGUAGES;

  protected choose(language: Language): void {
    this.choice.choose(language).subscribe({ error: (error: unknown) => this.errors.show(error) });
  }
}
