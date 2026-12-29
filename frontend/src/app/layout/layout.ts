import { NgTemplateOutlet } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { NgIcon, provideIcons } from '@ng-icons/core';
import {
  heroChevronDown,
  heroHome,
  heroLanguage,
  heroMagnifyingGlass,
  heroPlusCircle,
  heroUser,
  heroUserGroup,
} from '@ng-icons/heroicons/outline';
import { TranslatePipe } from '@ngx-translate/core';
import { UiAvatar } from '@vertyll/ui/avatar';
import { UiButton } from '@vertyll/ui/button';
import { UiDivider } from '@vertyll/ui/divider';
import { UiSideBar, UiSideBarHead, UiSideBarItem } from '@vertyll/ui/side-bar';
import { UiTabBar, UiTabBarItem } from '@vertyll/ui/tab-bar';
import { UiTooltip } from '@vertyll/ui/tooltip';
import { UiTopBar } from '@vertyll/ui/top-bar';
import { UiLink, UiText } from '@vertyll/ui/typography';
import { storedSignal } from '@vertyll/ui/utilities';
import { Session } from '../core/session/session';
import { More } from '../shared/more';
import { People } from '../shared/people';
import { AccountMenu } from './account-menu';
import { LanguageMenu } from './language-menu';
import { LegalMenu } from './legal-menu';
import { ThemeMenu } from './theme-menu';

/** What is around every page but that of a post: the places and the people at the side, or below on a phone. */
@Component({
  selector: 'app-layout',
  imports: [
    AccountMenu,
    LanguageMenu,
    LegalMenu,
    More,
    NgIcon,
    RouterLink,
    RouterLinkActive,
    NgTemplateOutlet,
    RouterOutlet,
    ThemeMenu,
    TranslatePipe,
    UiAvatar,
    UiButton,
    UiDivider,
    UiLink,
    UiSideBar,
    UiSideBarHead,
    UiSideBarItem,
    UiTabBar,
    UiTabBarItem,
    UiText,
    UiTopBar,
    UiTooltip,
  ],
  viewProviders: [
    provideIcons({
      heroChevronDown,
      heroHome,
      heroLanguage,
      heroMagnifyingGlass,
      heroPlusCircle,
      heroUser,
      heroUserGroup,
    }),
  ],
  templateUrl: './layout.html',
  styleUrl: './layout.css',
})
export class Layout {
  protected readonly session = inject(Session);
  protected readonly people = inject(People);

  /** The places, in their order at the side and below. */
  protected readonly places = [
    { path: '/', label: 'nav.forYou', icon: 'heroHome' },
    { path: '/following', label: 'nav.followed', icon: 'heroUserGroup' },
    { path: '/upload', label: 'nav.upload', icon: 'heroPlusCircle' },
    { path: '/search', label: 'nav.search', icon: 'heroMagnifyingGlass' },
  ];

  /** Whether the page fills exactly the window, as its route says, instead of growing with what is on it. */
  protected readonly full = signal(false);

  protected readonly year = new Date().getFullYear();
  protected readonly collapsed = storedSignal(
    'side_bar_collapsed',
    false,
    (value): value is boolean => typeof value === 'boolean',
  );

  /** How wide the side bar was dragged; none until it was. */
  protected readonly width = storedSignal<number | undefined>(
    'side_bar_width',
    undefined,
    (value): value is number | undefined => value === undefined || typeof value === 'number',
  );
}
