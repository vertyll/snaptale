import { Component, computed, effect, inject, input, untracked } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { UiButton } from '@vertyll/ui/button';
import { UiField, UiInput } from '@vertyll/ui/field';
import { UiHeading } from '@vertyll/ui/typography';
import { debounceTime, distinctUntilChanged, map } from 'rxjs';
import { More } from '../shared/more';
import { People } from '../shared/people';
import { PeopleSkeleton } from '../shared/people-skeleton';
import { PersonRow } from '../shared/person-row';
import { PostGrid } from '../shared/post-grid';
import { Posts } from '../shared/posts';

/** How long after the last key the search starts, in milliseconds. */
const PAUSE = 300;

/** People and videos by a word; before there is one, people to follow. The address keeps the word. */
@Component({
  selector: 'app-search-page',
  imports: [
    More,
    PeopleSkeleton,
    PersonRow,
    PostGrid,
    ReactiveFormsModule,
    TranslatePipe,
    UiButton,
    UiField,
    UiHeading,
    UiInput,
  ],
  templateUrl: './search-page.html',
  styleUrl: './search-page.css',
})
export class SearchPage {
  private readonly posts = inject(Posts);
  private readonly router = inject(Router);

  /** What is looked for, from the address. */
  readonly q = input<string>();

  protected readonly people = inject(People);
  protected readonly field = new FormControl('', { nonNullable: true });

  protected readonly found = computed(() => {
    const query = this.q()?.trim();
    return query ? { people: this.people.find(query), posts: this.posts.find(query) } : undefined;
  });

  constructor() {
    effect(() => this.handleQuery(this.q() ?? ''));
    this.field.valueChanges
      .pipe(
        debounceTime(PAUSE),
        map(query => query.trim()),
        distinctUntilChanged(),
        takeUntilDestroyed(),
      )
      .subscribe(query => void this.router.navigate([], { queryParams: { q: query || null }, replaceUrl: true }));
  }

  /** The address changed by itself, such as by going back. */
  private handleQuery(query: string): void {
    untracked(() => {
      if (query !== this.field.value.trim()) {
        this.field.setValue(query, { emitEvent: false });
      }
    });
  }
}
