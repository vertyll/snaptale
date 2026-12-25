import { DIALOG_DATA } from '@angular/cdk/dialog';
import { Component, inject } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { UiDialog } from '@vertyll/ui/dialog';
import { More } from '../shared/more';
import { People } from '../shared/people';
import { PeopleSkeleton } from '../shared/people-skeleton';
import { PersonRow } from '../shared/person-row';

/** Whose people are shown, and which. */
export interface FollowsOf {
  id: number;
  which: 'following' | 'followers';
}

/** The people someone follows, or those who follow them. */
@Component({
  selector: 'app-follows',
  imports: [More, PeopleSkeleton, PersonRow, TranslatePipe, UiDialog],
  templateUrl: './follows.html',
  styleUrl: './follows.css',
})
export class Follows {
  private readonly of = inject<FollowsOf>(DIALOG_DATA);
  private readonly people = inject(People);

  protected readonly following = this.of.which === 'following';
  protected readonly list = this.following ? this.people.followedBy(this.of.id) : this.people.followersOf(this.of.id);
}
