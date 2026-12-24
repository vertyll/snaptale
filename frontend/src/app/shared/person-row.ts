import { Component, computed, inject, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { UiAvatar } from '@vertyll/ui/avatar';
import { Session } from '../core/session/session';
import { FollowButton } from './follow-button';
import { HandlePipe } from './handle';
import { UserSummary } from './people';

/** A person in a list, with a button to follow them. */
@Component({
  selector: 'app-person-row',
  imports: [FollowButton, HandlePipe, RouterLink, UiAvatar],
  templateUrl: './person-row.html',
  styleUrl: './person-row.css',
})
export class PersonRow {
  private readonly me = inject(Session).me;

  readonly person = input.required<UserSummary>();

  /** Whether the person was followed when the list was loaded. */
  readonly followed = input(false);

  protected readonly isMe = computed(() => this.me()?.id === this.person().id);
}
