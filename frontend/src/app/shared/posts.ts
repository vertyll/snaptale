import { HttpClient, HttpEvent } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { finalize, Observable } from 'rxjs';
import { ErrorMessages } from '../core/errors/error-messages';
import { Session } from '../core/session/session';
import { CursorList, CursorPage } from './cursor-list';
import { UserSummary } from './people';

export interface Post {
  id: number;
  text: string;
  videoUrl: string;
  createdAt: string;
  author: UserSummary;
  authorFollowedByMe: boolean;
  likeCount: number;
  commentCount: number;
  likedByMe: boolean;
}

/** The posts of the back end, and what is done with one wherever it shows. */
@Injectable({ providedIn: 'root' })
export class Posts {
  private readonly http = inject(HttpClient);
  private readonly session = inject(Session);
  private readonly errors = inject(ErrorMessages);
  private readonly liking = new Set<number>();

  all(): CursorList<Post> {
    return this.list('/api/posts');
  }

  /** The posts of the people the signed-in person follows. */
  ofFollowed(): CursorList<Post> {
    return this.list('/api/me/feed');
  }

  /** The posts the signed-in person liked, from the one liked last. */
  liked(): CursorList<Post> {
    return this.list('/api/me/likes');
  }

  ofAuthor(id: number): CursorList<Post> {
    return this.list(`/api/users/${id}/posts`);
  }

  find(query: string): CursorList<Post> {
    return this.list('/api/posts', { query });
  }

  /** Sends a new post, and says how much of it has gone. */
  publish(video: File, text: string): Observable<HttpEvent<Post>> {
    const data = new FormData();
    data.append('video', video);
    data.append('text', text);
    return this.http.post<Post>('/api/posts', data, { observe: 'events', reportUploadProgress: true });
  }

  delete(id: number): Observable<unknown> {
    return this.http.delete(`/api/posts/${id}`);
  }

  /**
   * Likes the post, or takes the like back. It shows at once, and goes back if the back end refuses: `show` puts the
   * post as it now is in the place of the one before.
   */
  toggleLike(post: Post, show: (post: Post) => void): void {
    this.session.whenSignedIn(() => {
      if (this.liking.has(post.id)) {
        return;
      }
      this.liking.add(post.id);
      const address = `/api/posts/${post.id}/like`;
      show({ ...post, likedByMe: !post.likedByMe, likeCount: post.likeCount + (post.likedByMe ? -1 : 1) });
      (post.likedByMe ? this.http.delete(address) : this.http.put(address, null))
        .pipe(finalize(() => this.liking.delete(post.id)))
        .subscribe({
          error: (error: unknown) => {
            show(post);
            this.errors.show(error);
          },
        });
    });
  }

  private list(address: string, params: Record<string, string> = {}): CursorList<Post> {
    return new CursorList(after => this.http.get<CursorPage<Post>>(address, { params: { ...params, after } }));
  }
}
