import { HttpClient, httpResource } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { ErrorMessages } from '../core/errors/error-messages';
import { Session } from '../core/session/session';
import { CursorList, CursorPage } from './cursor-list';
import { entriesOf } from './entries-of';

export interface UserSummary {
  id: string;
  name: string;
  avatar_url: string | null;
}

export interface PersonCard extends UserSummary {
  followed_by_me: boolean;
}

/** People to follow and those followed. Whom the person has followed since the page opened holds on every view. */
@Injectable({ providedIn: 'root' })
export class People {
  private readonly http = inject(HttpClient);
  private readonly session = inject(Session);
  private readonly errors = inject(ErrorMessages);
  private readonly changes = signal<ReadonlyMap<string, boolean>>(new Map());

  private readonly saved = signal(0);

  /** Goes up each time the back end has taken a change of whom the person follows. */
  readonly revision = this.saved.asReadonly();

  private readonly suggestions = httpResource<UserSummary[]>(() => '/api/users/suggested', {
    parse: entriesOf<UserSummary>,
    defaultValue: [],
  });

  /** The people the signed-in person follows, from the one followed last. */
  readonly followed = computed(() =>
    this.session.signedIn()
      ? new CursorList<UserSummary>(cursor =>
          this.http.get<CursorPage<UserSummary>>('/api/me/following', { params: { cursor } }),
        )
      : undefined,
  );

  /** Empty as well when they could not be loaded: they are an extra beside the page. */
  readonly suggested = computed(() => {
    const people = this.suggestions.hasValue() ? this.suggestions.value() : [];
    return people.filter(({ id }) => !this.changes().get(id));
  });

  find(query: string): CursorList<PersonCard> {
    return new CursorList(cursor =>
      this.http.get<CursorPage<PersonCard>>('/api/users', { params: { q: query, cursor } }),
    );
  }

  /** The people someone follows. */
  followedBy(id: string): CursorList<PersonCard> {
    return this.of(id, 'following');
  }

  /** The people who follow someone. */
  followersOf(id: string): CursorList<PersonCard> {
    return this.of(id, 'followers');
  }

  /** Whether a person is followed now; `loaded` is whether they were when the page was loaded. */
  isFollowed(id: string, loaded: boolean): boolean {
    return this.changes().get(id) ?? loaded;
  }

  /** Follows a person, or stops to. It shows at once, and goes back if the back end refuses. */
  follow(person: UserSummary, follow: boolean): void {
    this.session.whenSignedIn(() => {
      const address = `/api/me/following/${person.id}`;
      this.show(person, follow);
      (follow ? this.http.put(address, null) : this.http.delete(address)).subscribe({
        next: () => this.saved.update(revision => revision + 1),
        error: (error: unknown) => {
          this.show(person, !follow);
          this.errors.show(error);
        },
      });
    });
  }

  private of(id: string, which: 'followers' | 'following'): CursorList<PersonCard> {
    return new CursorList(cursor =>
      this.http.get<CursorPage<PersonCard>>(`/api/users/${id}/${which}`, { params: { cursor } }),
    );
  }

  private show({ id, name, avatar_url }: UserSummary, followed: boolean): void {
    this.changes.update(changes => new Map(changes).set(id, followed));
    if (followed) {
      this.followed()?.addFirst({ id, name, avatar_url });
    } else {
      this.followed()?.remove(id);
    }
  }
}
