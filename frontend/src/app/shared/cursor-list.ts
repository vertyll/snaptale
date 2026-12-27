import { signal, WritableSignal } from '@angular/core';
import { finalize, Observable } from 'rxjs';
import { Message, messageOf } from '../core/errors/api-error';

/** A part of a list of the back end, and the address of the part after it. */
export interface CursorPage<Item> {
  items: Item[];
  /** None on the last part. */
  next?: string;
}

/** A list loaded a part at a time, as far as the person has got in it. */
export class CursorList<Item extends { id: string }> {
  private readonly next: WritableSignal<string | undefined>;
  private readonly state = signal<readonly Item[]>([]);
  private readonly busy = signal(false);
  private readonly renewing = signal(false);
  private readonly failed = signal<Message | undefined>(undefined);

  readonly items = this.state.asReadonly();
  readonly loading = this.busy.asReadonly();
  readonly failure = this.failed.asReadonly();

  /** Whether the list is being loaded anew; what was loaded before shows until then. */
  readonly refreshing = this.renewing.asReadonly();

  /**
   * @param first - the address of the first part; those of the others come with the part before
   * @param read - asks for the part at an address
   */
  constructor(
    private readonly first: string,
    private readonly read: (address: string) => Observable<CursorPage<Item>>,
  ) {
    this.next = signal<string | undefined>(first);
  }

  hasMore(): boolean {
    return this.next() !== undefined;
  }

  /** Whether the whole list is known, and there is nothing in it. */
  empty(): boolean {
    return !this.hasMore() && !this.state().length;
  }

  /** Loads the first part, unless something has been loaded before. */
  start(): void {
    if (this.next() === this.first && !this.failed()) {
      this.loadMore();
    }
  }

  loadMore(): void {
    const address = this.next();
    if (address === undefined || this.busy()) {
      return;
    }
    this.busy.set(true);
    this.failed.set(undefined);
    this.read(address)
      .pipe(finalize(() => this.busy.set(false)))
      .subscribe({
        next: ({ items, next }) => {
          this.state.update(before => [...before, ...items]);
          this.next.set(next);
        },
        error: (error: unknown) => this.failed.set(messageOf(error)),
      });
  }

  /** Loads the first part again, in the place of everything loaded before. */
  refresh(): void {
    if (this.busy()) {
      return;
    }
    this.busy.set(true);
    this.renewing.set(true);
    this.failed.set(undefined);
    this.read(this.first)
      .pipe(
        finalize(() => {
          this.busy.set(false);
          this.renewing.set(false);
        }),
      )
      .subscribe({
        next: ({ items, next }) => {
          this.state.set(items);
          this.next.set(next);
        },
        error: (error: unknown) => this.failed.set(messageOf(error)),
      });
  }

  addFirst(item: Item): void {
    this.state.update(items => [item, ...items.filter(({ id }) => id !== item.id)]);
  }

  replace(item: Item): void {
    this.state.update(items => items.map(other => (other.id === item.id ? item : other)));
  }

  remove(id: string): void {
    this.state.update(items => items.filter(item => item.id !== id));
  }
}
