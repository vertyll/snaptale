import { HttpClient } from '@angular/common/http';
import { Component, computed, ElementRef, inject, input, output, signal, viewChild } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { heroPaperAirplane, heroTrash } from '@ng-icons/heroicons/outline';
import { TranslatePipe } from '@ngx-translate/core';
import { UiAvatar } from '@vertyll/ui/avatar';
import { UiButton } from '@vertyll/ui/button';
import { UiInput } from '@vertyll/ui/field';
import { UiRelativeTimePipe } from '@vertyll/ui/pipes';
import { UiTooltip } from '@vertyll/ui/tooltip';
import { finalize } from 'rxjs';
import { ErrorMessages } from '../core/errors/error-messages';
import { Session } from '../core/session/session';
import { CursorList, CursorPage } from './cursor-list';
import { Deletion } from './deletion';
import { More } from './more';
import { UserSummary } from './people';
import { PeopleSkeleton } from './people-skeleton';
import { Post } from './posts';

interface Comment {
  id: string;
  text: string;
  created_at: string;
  author: UserSummary;
}

/** The comments of a post, from the newest, and a field for another. It fills the height it is given. */
@Component({
  selector: 'app-comments',
  imports: [
    More,
    NgIcon,
    PeopleSkeleton,
    ReactiveFormsModule,
    RouterLink,
    TranslatePipe,
    UiAvatar,
    UiButton,
    UiInput,
    UiRelativeTimePipe,
    UiTooltip,
  ],
  viewProviders: [provideIcons({ heroPaperAirplane, heroTrash })],
  templateUrl: './comments.html',
  styleUrl: './comments.css',
})
export class Comments {
  private readonly http = inject(HttpClient);
  private readonly deletion = inject(Deletion);
  private readonly errors = inject(ErrorMessages);
  private readonly scroller = viewChild.required<ElementRef<HTMLElement>>('scroller');
  private readonly postId = computed(() => this.post().id);
  private readonly address = computed(() => `/api/posts/${this.postId()}/comments`);

  readonly post = input.required<Post>();

  /** The post with the new number of its comments. */
  readonly changed = output<Post>();

  protected readonly session = inject(Session);
  protected readonly form = new FormGroup({ text: new FormControl('', { nonNullable: true }) });
  protected readonly sending = signal(false);

  protected readonly comments = computed(() => {
    const address = this.address();
    return new CursorList<Comment>(cursor => this.http.get<CursorPage<Comment>>(address, { params: { cursor } }));
  });

  protected canDelete(comment: Comment): boolean {
    const me = this.session.me()?.id;
    return me === comment.author.id || me === this.post().author.id;
  }

  protected send(): void {
    const text = this.form.controls.text.value;
    if (!text.trim() || this.sending()) {
      return;
    }
    const comments = this.comments();
    this.sending.set(true);
    this.http
      .post<Comment>(this.address(), { text })
      .pipe(finalize(() => this.sending.set(false)))
      .subscribe({
        next: comment => {
          this.form.reset();
          comments.addFirst(comment);
          this.count(1);
          this.scroller().nativeElement.scrollTo({ top: 0 });
        },
        error: (error: unknown) => this.errors.show(error),
      });
  }

  protected async delete({ id }: Comment): Promise<void> {
    const confirmed = await this.deletion.confirm('post.deleteComment', 'post.confirmDeleteComment');
    if (confirmed) {
      const comments = this.comments();
      this.http.delete(`${this.address()}/${id}`).subscribe({
        next: () => {
          comments.remove(id);
          this.count(-1);
        },
        error: (error: unknown) => this.errors.show(error),
      });
    }
  }

  private count(by: number): void {
    const post = this.post();
    this.changed.emit({ ...post, comment_count: post.comment_count + by });
  }
}
