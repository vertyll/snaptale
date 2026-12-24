import { Pipe, PipeTransform } from '@angular/core';

/** A person's name as SnapTale writes it for short: `Ada Lovelace` is `@adalovelace`. */
@Pipe({ name: 'handle' })
export class HandlePipe implements PipeTransform {
  transform(name: string): string {
    return `@${name.replaceAll(/\s+/g, '').toLowerCase()}`;
  }
}
