import { Component, effect, input, model, signal, untracked } from '@angular/core';
import { UiInput, UiInputGroup } from '@vertyll/ui/field';
import { debouncedSignal } from '@vertyll/ui/utilities';

const REST_MS = 300;

/** The field a list is searched with; it says what was typed once the typing has paused. */
@Component({
  selector: 'app-search-field',
  imports: [UiInput, UiInputGroup],
  template: `
    <ui-input-group [clearLabel]="clearLabel()">
      <input
        uiInput
        type="search"
        autocomplete="off"
        [placeholder]="label()"
        [attr.aria-label]="label()"
        [value]="typed()"
        (input)="type($event)"
      />
    </ui-input-group>
  `,
  styles: `
    :host {
      display: block;
      width: min(22rem, 100%);
    }
  `,
})
export class SearchField {
  /** What is searched; already translated. */
  readonly label = input.required<string>();
  readonly clearLabel = input.required<string>();
  readonly query = model.required<string>();

  protected readonly typed = signal('');
  private readonly rested = debouncedSignal(this.typed, REST_MS);

  constructor() {
    effect(() => this.typed.set(this.query()));
    effect(() => this.search(this.rested()));
  }

  protected type(event: Event): void {
    this.typed.set((event.target as HTMLInputElement).value);
  }

  /** Cleared from outside while the typing rests, the field already holds something newer than what has rested. */
  private search(text: string): void {
    if (text === untracked(this.typed)) {
      this.query.set(text);
    }
  }
}
