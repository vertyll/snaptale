import { linkedSignal, Resource, Signal } from '@angular/core';

/** The last value a resource gave, kept while it loads anew, so that a page does not empty between two answers. */
export function latest<T>(resource: Resource<T | undefined>): Signal<T | undefined> {
  return linkedSignal<T | undefined, T | undefined>({
    source: () => (resource.hasValue() ? resource.value() : undefined),
    computation: (value, previous) => value ?? previous?.value,
  }).asReadonly();
}
