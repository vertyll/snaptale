import { Location } from '@angular/common';
import { httpResource } from '@angular/common/http';
import { Component, computed, effect, inject, input, numberAttribute } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { NgIcon, provideIcons } from '@ng-icons/core';
import {
  heroChevronDown,
  heroChevronUp,
  heroHeart,
  heroShare,
  heroTrash,
  heroXMark,
} from '@ng-icons/heroicons/outline';
import { heroHeartSolid } from '@ng-icons/heroicons/solid';
import { TranslatePipe } from '@ngx-translate/core';
import { UiAvatar } from '@vertyll/ui/avatar';
import { UiButton } from '@vertyll/ui/button';
import { UiCompactPipe, UiRelativeTimePipe } from '@vertyll/ui/pipes';
import { UiTooltip } from '@vertyll/ui/tooltip';
import { ErrorMessages } from '../core/errors/error-messages';
import { PageTitle } from '../core/page-title';
import { Session } from '../core/session/session';
import { Comments } from '../shared/comments';
import { Deletion } from '../shared/deletion';
import { FollowButton } from '../shared/follow-button';
import { isFreeKey } from '../shared/free-key';
import { HandlePipe } from '../shared/handle';
import { LoadFailure } from '../shared/load-failure';
import { PeopleSkeleton } from '../shared/people-skeleton';
import { Player } from '../shared/player';
import { Post, Posts } from '../shared/posts';
import { Share } from '../shared/share';

type PostReference = Pick<Post, 'id'>;

interface PostDetails {
  post: Post;
  newer: PostReference | null;
  older: PostReference | null;
}

/** One video over the whole window, with its comments, and the author's others before and after it. */
@Component({
  selector: 'app-post-page',
  imports: [
    Comments,
    HandlePipe,
    LoadFailure,
    NgIcon,
    Player,
    RouterLink,
    TranslatePipe,
    UiAvatar,
    UiButton,
    UiCompactPipe,
    UiRelativeTimePipe,
    PeopleSkeleton,
    FollowButton,
    UiTooltip,
  ],
  viewProviders: [
    provideIcons({
      heroChevronDown,
      heroChevronUp,
      heroHeart,
      heroHeartSolid,
      heroShare,
      heroTrash,
      heroXMark,
    }),
  ],
  templateUrl: './post-page.html',
  styleUrl: './post-page.css',
  host: {
    '(document:keydown.arrowup)': 'press($event, neighbors().newer)',
    '(document:keydown.arrowdown)': 'press($event, neighbors().older)',
    '(document:keydown.escape)': 'leave($event)',
  },
})
export class PostPage {
  private readonly posts = inject(Posts);
  private readonly session = inject(Session);
  private readonly router = inject(Router);
  private readonly location = inject(Location);
  private readonly deletion = inject(Deletion);
  private readonly errors = inject(ErrorMessages);
  private readonly title = inject(PageTitle);

  /** Whether SnapTale opened the page itself, so that going back stays in it. */
  private readonly cameFromInside = this.router.currentNavigation()?.previousNavigation != null;

  readonly id = input.required({ transform: numberAttribute });

  protected readonly share = inject(Share);
  protected readonly details = httpResource<PostDetails>(() => `/api/posts/${this.id()}`);

  protected readonly neighbors = computed(() => {
    const details = this.details.hasValue() ? this.details.value() : undefined;
    return { newer: details?.newer?.id ?? null, older: details?.older?.id ?? null };
  });

  constructor() {
    effect(() => this.handleText());
  }

  protected isMine({ author }: Post): boolean {
    return this.session.me()?.id === author.id;
  }

  protected goTo(id: number | null): void {
    if (id !== null) {
      void this.router.navigate(['/post', id], { replaceUrl: true });
    }
  }

  protected press(event: Event, id: number | null): void {
    if (isFreeKey(event)) {
      event.preventDefault();
      this.goTo(id);
    }
  }

  protected leave(event: Event): void {
    if (isFreeKey(event)) {
      this.close();
    }
  }

  protected close(): void {
    if (this.cameFromInside) {
      this.location.back();
    } else {
      void this.router.navigateByUrl('/');
    }
  }

  protected toggleLike(post: Post): void {
    this.posts.toggleLike(post, changed => this.show(changed));
  }

  protected show(post: Post): void {
    this.details.update(details => details && { ...details, post });
  }

  protected async delete({ author, id }: Post): Promise<void> {
    const confirmed = await this.deletion.confirm('post.delete', 'post.confirmDelete');
    if (confirmed) {
      this.posts.delete(id).subscribe({
        next: () => void this.router.navigate(['/profile', author.id], { replaceUrl: true }),
        error: (error: unknown) => this.errors.show(error),
      });
    }
  }

  private handleText(): void {
    if (this.details.hasValue()) {
      this.title.show(this.details.value().post.text);
    }
  }
}
