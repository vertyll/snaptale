import { httpResource } from '@angular/common/http';
import { Component, computed, effect, inject, input, numberAttribute } from '@angular/core';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { heroPencil, heroShare } from '@ng-icons/heroicons/outline';
import { TranslatePipe } from '@ngx-translate/core';
import { UiAvatar } from '@vertyll/ui/avatar';
import { UiButton } from '@vertyll/ui/button';
import { UiDialogs } from '@vertyll/ui/dialog';
import { UiCompactPipe } from '@vertyll/ui/pipes';
import { UiPreviewFile } from '@vertyll/ui/preview';
import { UiSkeleton } from '@vertyll/ui/skeleton';
import { UiTab, UiTabs } from '@vertyll/ui/tabs';
import { UiTooltip } from '@vertyll/ui/tooltip';
import { UiHeading } from '@vertyll/ui/typography';
import { PageTitle } from '../core/page-title';
import { Session } from '../core/session/session';
import { FollowButton } from '../shared/follow-button';
import { HandlePipe } from '../shared/handle';
import { LoadFailure } from '../shared/load-failure';
import { People } from '../shared/people';
import { PostGrid } from '../shared/post-grid';
import { Posts } from '../shared/posts';
import { Share } from '../shared/share';
import { EditProfile } from './edit-profile';
import { Follows, FollowsOf } from './follows';
import { Picture } from './picture';

interface Profile {
  user: { id: number; name: string; bio: string | null; avatar_url: string | null; joined_at: string };
  follows: { followers: number; following: number };
  likes: number;
  followed_by_me: boolean;
}

/** A person: who they are, whom they follow, and their videos; to themselves also those they liked. */
@Component({
  selector: 'app-profile-page',
  imports: [
    FollowButton,
    HandlePipe,
    LoadFailure,
    NgIcon,
    PostGrid,
    TranslatePipe,
    UiAvatar,
    UiButton,
    UiCompactPipe,
    UiHeading,
    UiTooltip,
    UiSkeleton,
    UiTab,
    UiTabs,
  ],
  viewProviders: [provideIcons({ heroPencil, heroShare })],
  templateUrl: './profile-page.html',
  styleUrl: './profile-page.css',
})
export class ProfilePage {
  private readonly source = inject(Posts);
  private readonly session = inject(Session);
  private readonly dialogs = inject(UiDialogs);
  private readonly title = inject(PageTitle);
  private readonly people = inject(People);

  readonly id = input.required({ transform: numberAttribute });

  protected readonly share = inject(Share);
  protected readonly profile = httpResource<Profile>(() => `/api/users/${this.id()}`);
  protected readonly isMe = computed(() => this.session.me()?.id === this.id());
  protected readonly posts = computed(() => this.source.ofAuthor(this.id()));
  protected readonly liked = computed(() => (this.isMe() ? this.source.liked() : undefined));

  constructor() {
    effect(() => this.handleName());
  }

  protected countsOf({
    follows,
    likes,
    followed_by_me,
  }: Profile): { key: string; count: number; which?: FollowsOf['which'] }[] {
    const changed = Number(this.people.isFollowed(this.id(), followed_by_me)) - Number(followed_by_me);
    return [
      { key: 'profile.following', count: follows.following, which: 'following' },
      { key: 'profile.followers', count: follows.followers + changed, which: 'followers' },
      { key: 'profile.likes', count: likes },
    ];
  }

  protected showPeople(which: FollowsOf['which']): void {
    const data: FollowsOf = { id: this.id(), which };
    this.dialogs.open(Follows, { data });
  }

  protected showPicture(data: UiPreviewFile): void {
    this.dialogs.open(Picture, { data });
  }

  protected edit(): void {
    this.dialogs.open(EditProfile).closed.subscribe(() => this.profile.reload());
  }

  private handleName(): void {
    if (this.profile.hasValue()) {
      this.title.show(this.profile.value().user.name);
    }
  }
}
