import { booleanAttribute, Component, input } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { UiEmptyState } from '@vertyll/ui/empty-state';
import { UiSkeleton } from '@vertyll/ui/skeleton';
import { CursorList } from './cursor-list';
import { More } from './more';
import { PostTile } from './post-tile';
import { Post } from './posts';

/** Posts beside each other, more of them as the end comes into view. */
@Component({
  selector: 'app-post-grid',
  imports: [More, PostTile, TranslatePipe, UiEmptyState, UiSkeleton],
  template: `
    <div class="tiles" [class.captioned]="captioned()">
      @for (post of posts().items(); track post.id) {
        <app-post-tile [post]="post" [captioned]="captioned()" />
      }
    </div>
    @if (posts().empty()) {
      <ui-empty-state [heading]="emptyHeading() | translate" />
    }
    <app-more [list]="posts()">
      <div class="tiles" [class.captioned]="captioned()">
        @for (place of places; track place) {
          <ui-skeleton shape="block" />
        }
      </div>
    </app-more>
  `,
  styleUrl: './post-grid.css',
})
export class PostGrid {
  readonly posts = input.required<CursorList<Post>>();

  /** What it says without a post, as a key of the catalogue. */
  readonly emptyHeading = input.required<string>();

  /** Whether the text and the author stand under each, for posts of different people. */
  readonly captioned = input(false, { transform: booleanAttribute });

  protected readonly places = [1, 2, 3, 4, 5, 6];
}
