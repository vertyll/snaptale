import { Component, inject } from '@angular/core';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { heroComputerDesktop, heroMoon, heroSun } from '@ng-icons/heroicons/outline';
import { TranslatePipe } from '@ngx-translate/core';
import { UiMenu, UiMenuItem, UiMenuTrigger } from '@vertyll/ui/menu';
import { UiTooltip } from '@vertyll/ui/tooltip';
import { UiTopBarAction } from '@vertyll/ui/top-bar';
import { UiScheme, UiTheme } from '@vertyll/ui/utilities';

/** Whether SnapTale is light, dark, or as the system is. Its icon is the choice in force. */
@Component({
  selector: 'app-theme-menu',
  imports: [NgIcon, TranslatePipe, UiMenu, UiMenuItem, UiMenuTrigger, UiTooltip, UiTopBarAction],
  viewProviders: [provideIcons({ heroComputerDesktop, heroMoon, heroSun })],
  templateUrl: './theme-menu.html',
})
export class ThemeMenu {
  protected readonly theme = inject(UiTheme);
  protected readonly schemes: readonly UiScheme[] = ['system', 'light', 'dark'];
  protected readonly icons: Record<UiScheme, string> = {
    system: 'heroComputerDesktop',
    light: 'heroSun',
    dark: 'heroMoon',
  };
}
