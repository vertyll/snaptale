import { Component, computed, inject, input, signal } from '@angular/core';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { heroCheck, heroUserPlus } from '@ng-icons/heroicons/outline';
import { TranslatePipe } from '@ngx-translate/core';
import { UiButton, UiButtonSize } from '@vertyll/ui/button';
import { People, UserSummary } from './people';

/** Follows a person, and says that they are followed; pressed again, it stops to. */
@Component({
  selector: 'app-follow-button',
  imports: [NgIcon, TranslatePipe, UiButton],
  viewProviders: [provideIcons({ heroCheck, heroUserPlus })],
  templateUrl: './follow-button.html',
  styleUrl: './follow-button.css',
})
export class FollowButton {
  private readonly people = inject(People);

  readonly person = input.required<UserSummary>();

  /** Whether the person was followed when the page was loaded. */
  readonly followed = input(false);

  readonly size = input<UiButtonSize>('medium');

  protected readonly follows = computed(() => this.people.isFollowed(this.person().id, this.followed()));

  /** Only what a press has changed moves, not a page that opens. */
  protected readonly pressed = signal(false);

  protected toggle(): void {
    this.pressed.set(true);
    this.people.follow(this.person(), !this.follows());
  }
}
