/** A whole list, as the back end sends it: in an object, so that a page or a total can join it later. */
interface ListOf<T> {
  items: T[];
}

/** Takes the entries out of a list; for the `parse` of a resource. */
export function entriesOf<T>(body: unknown): T[] {
  return (body as ListOf<T>).items;
}
