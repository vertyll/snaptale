import { Component, computed, inject, input, output, signal, viewChild } from '@angular/core';
import { RouterLink } from '@angular/router';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { heroCheck, heroPlus } from '@ng-icons/heroicons/outline';
import { heroChatBubbleOvalLeftSolid, heroHeartSolid, heroShareSolid } from '@ng-icons/heroicons/solid';
import { TranslatePipe } from '@ngx-translate/core';
import { UiAvatar } from '@vertyll/ui/avatar';
import { UiExpandableText } from '@vertyll/ui/expandable-text';
import { UiCompactPipe, UiRelativeTimePipe } from '@vertyll/ui/pipes';
import { Session } from '../core/session/session';
import { HandlePipe } from '../shared/handle';
import { People } from '../shared/people';
import { Player } from '../shared/player';
import { Post, Posts } from '../shared/posts';
import { Share } from '../shared/share';

/** A video of the feed, with who made it on it and what can be done with it at its side. */
@Component({
  selector: 'app-feed-post',
  imports: [
    HandlePipe,
    NgIcon,
    Player,
    RouterLink,
    TranslatePipe,
    UiAvatar,
    UiExpandableText,
    UiCompactPipe,
    UiRelativeTimePipe,
  ],
  viewProviders: [provideIcons({ heroChatBubbleOvalLeftSolid, heroCheck, heroHeartSolid, heroPlus, heroShareSolid })],
  templateUrl: './feed-post.html',
  styleUrl: './feed-post.css',
})
export class FeedPost {
  private readonly posts = inject(Posts);
  private readonly session = inject(Session);
  private readonly player = viewChild(Player);

  readonly post = input.required<Post>();

  /** Whether it is the one looked at. */
  readonly active = input.required<boolean>();

  /** Whether its video is loaded; the others keep only their place. */
  readonly near = input.required<boolean>();
  readonly commentsOpen = input.required<boolean>();

  /** The post as it is after a like. */
  readonly changed = output<Post>();

  /** The comments were asked for, or sent away. */
  readonly comments = output();

  private readonly people = inject(People);
  protected readonly share = inject(Share);
  protected readonly follows = computed(() =>
    this.people.isFollowed(this.post().author.id, this.post().author.followed_by_me),
  );
  protected readonly isMine = computed(() => this.session.me()?.id === this.post().author.id);

  /** Only what a press has changed moves, not a post that comes into view. */
  protected readonly followPressed = signal(false);
  protected readonly likePressed = signal(false);

  toggle(): void {
    this.player()?.toggle();
  }

  protected toggleFollow(): void {
    this.followPressed.set(true);
    this.people.follow(this.post().author, !this.follows());
  }

  protected toggleLike(): void {
    this.likePressed.set(true);
    this.posts.toggleLike(this.post(), post => this.changed.emit(post));
  }
}
