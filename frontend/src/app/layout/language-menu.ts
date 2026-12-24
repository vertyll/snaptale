import { Component, inject } from '@angular/core';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { heroGlobeAlt } from '@ng-icons/heroicons/outline';
import { TranslatePipe } from '@ngx-translate/core';
import { UiMenu, UiMenuItem, UiMenuTrigger } from '@vertyll/ui/menu';
import { UiTooltip } from '@vertyll/ui/tooltip';
import { UiTopBarAction } from '@vertyll/ui/top-bar';
import { LANGUAGES, LanguageChoice } from '../core/i18n/language-choice';

/** The language SnapTale is shown in. */
@Component({
  selector: 'app-language-menu',
  imports: [NgIcon, TranslatePipe, UiMenu, UiMenuItem, UiMenuTrigger, UiTooltip, UiTopBarAction],
  viewProviders: [provideIcons({ heroGlobeAlt })],
  templateUrl: './language-menu.html',
})
export class LanguageMenu {
  protected readonly choice = inject(LanguageChoice);
  protected readonly languages = LANGUAGES;
}
