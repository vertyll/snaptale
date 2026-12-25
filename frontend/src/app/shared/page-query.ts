import { computed, Signal, WritableSignal } from '@angular/core';
import { querySignal } from '@vertyll/ui/router';
import { storedSignal } from '@vertyll/ui/utilities';

/** How many rows a page of a list may have. */
export const PAGE_SIZES: readonly number[] = [5, 10, 20, 50, 100];

export interface PageQuery {
  /** The page shown, from 1. */
  readonly page: Signal<number>;
  readonly set: (page: number) => void;
  /** How many rows a page has. */
  readonly size: WritableSignal<number>;
}

/** The page of a list: its number is kept in the address, its size in the browser, the same for every list. */
export function pageQuery(): PageQuery {
  const query = querySignal('page', { isValid: value => /^[1-9]\d{0,6}$/.test(value) });
  return {
    page: computed(() => Number(query() || 1)),
    set: page => query.set(page === 1 ? '' : String(page)),
    size: storedSignal('page_size', 10, (value): value is number => PAGE_SIZES.includes(value as number)),
  };
}
