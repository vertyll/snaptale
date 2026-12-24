import {
  booleanAttribute,
  Component,
  computed,
  effect,
  ElementRef,
  inject,
  input,
  linkedSignal,
  signal,
  untracked,
  viewChild,
  viewChildren,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NavigationStart, Router } from '@angular/router';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { heroArrowPath, heroChevronDown, heroChevronUp, heroXMark } from '@ng-icons/heroicons/outline';
import { TranslatePipe } from '@ngx-translate/core';
import { UiAlert } from '@vertyll/ui/alert';
import { UiButton } from '@vertyll/ui/button';
import { UiEmptyState } from '@vertyll/ui/empty-state';
import { UiPullToRefresh } from '@vertyll/ui/pull-to-refresh';
import { UiSkeleton } from '@vertyll/ui/skeleton';
import { UiTooltip } from '@vertyll/ui/tooltip';
import { filter } from 'rxjs';
import { Comments } from '../shared/comments';
import { CursorList } from '../shared/cursor-list';
import { isFreeKey } from '../shared/free-key';
import { More } from '../shared/more';
import { People } from '../shared/people';
import { PersonRow } from '../shared/person-row';
import { Post, Posts } from '../shared/posts';
import { Sound } from '../shared/sound';
import { FeedPost } from './feed-post';

/** How many posts before the end the next part is asked for. */
const AHEAD = 4;

/** How far from the post looked at the others are kept ready; the rest hold only their place. */
const NEAR = 1;

/**
 * Videos one at a time, each over the whole height: everyone's, or those of the people followed. The comments of the
 * one looked at open beside it, or over its lower part on a phone.
 */
@Component({
  selector: 'app-feed-page',
  imports: [
    Comments,
    FeedPost,
    More,
    NgIcon,
    PersonRow,
    TranslatePipe,
    UiAlert,
    UiButton,
    UiEmptyState,
    UiPullToRefresh,
    UiSkeleton,
    UiTooltip,
  ],
  viewProviders: [provideIcons({ heroArrowPath, heroChevronDown, heroChevronUp, heroXMark })],
  templateUrl: './feed-page.html',
  styleUrl: './feed-page.css',
  host: {
    '(document:keydown)': 'press($event)',
  },
})
export class FeedPage {
  private readonly source = inject(Posts);
  private readonly sound = inject(Sound);
  private readonly scroller = viewChild.required('scroller', { read: ElementRef<HTMLElement> });
  private readonly views = viewChildren(FeedPost);

  /** Only the posts of the people followed, from the route. */
  readonly followed = input(false, { transform: booleanAttribute });

  /** `failed` in the address the back end leads to after a sign-in it had to refuse. */
  readonly login = input<string>();

  protected readonly people = inject(People);

  /** A feed without a post is asked for anew once the person follows someone; another one keeps its place. */
  protected readonly posts = linkedSignal<{ followed: boolean; revision: number }, CursorList<Post>>({
    source: () => ({ followed: this.followed(), revision: this.people.revision() }),
    computation: ({ followed }, before) => {
      if (before?.source.followed === followed && !untracked(() => before.value.empty())) {
        return before.value;
      }
      return followed ? this.source.ofFollowed() : this.source.all();
    },
  });

  protected readonly index = signal(0);
  protected readonly current = computed(() => this.posts().items().at(this.index()));
  protected readonly commentsOpen = signal(false);

  constructor() {
    effect(() => this.handleEnd(this.index()));
    // The link of the page pressed on the page itself.
    const router = inject(Router);
    router.events
      .pipe(
        filter(event => event instanceof NavigationStart && event.url === router.url),
        takeUntilDestroyed(),
      )
      .subscribe(() => this.refresh());
  }

  protected isNear(index: number): boolean {
    return Math.abs(index - this.index()) <= NEAR;
  }

  /** The post looked at is the one that fills the place; each is as high as it. */
  protected follow(): void {
    const { scrollTop, clientHeight } = this.scroller().nativeElement;
    this.index.set(Math.round(scrollTop / clientHeight));
  }

  protected goTo(index: number): void {
    const { nativeElement } = this.scroller();
    nativeElement.scrollTo({ top: index * nativeElement.clientHeight, behavior: 'smooth' });
  }

  protected refresh(): void {
    this.goTo(0);
    this.posts().refresh();
  }

  protected toggleComments(): void {
    this.commentsOpen.update(open => !open);
  }

  protected replace(post: Post): void {
    this.posts().replace(post);
  }

  protected press(event: KeyboardEvent): void {
    if (!isFreeKey(event) || event.ctrlKey || event.metaKey || event.altKey) {
      return;
    }
    const post = this.current();
    switch (event.key) {
      case 'ArrowDown':
        this.goTo(this.index() + 1);
        break;
      case 'ArrowUp':
        this.goTo(this.index() - 1);
        break;
      case 'r':
        this.refresh();
        break;
      case 'm':
        this.sound.toggle();
        break;
      case 'l':
        if (post) {
          this.source.toggleLike(post, changed => this.replace(changed));
        }
        break;
      case 'k':
        this.views()
          .find(view => view.active())
          ?.toggle();
        break;
      case 'Escape':
        this.commentsOpen.set(false);
        break;
      default:
        return;
    }
    event.preventDefault();
  }

  private handleEnd(index: number): void {
    const posts = this.posts();
    untracked(() => {
      if (index > 0 && index >= posts.items().length - AHEAD && !posts.failure()) {
        posts.loadMore();
      }
    });
  }
}
