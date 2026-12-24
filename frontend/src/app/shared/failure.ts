import { Component, input } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { UiText } from '@vertyll/ui/typography';
import { Message } from '../core/errors/api-error';

/** Says why what the person did could not be done, once there is something to say. */
@Component({
  selector: 'app-failure',
  imports: [TranslatePipe, UiText],
  template: `
    @if (failure(); as failure) {
      <p uiText tone="danger" role="alert">{{ failure.code | translate: failure.args }}</p>
    }
  `,
  styles: `
    p {
      margin: 0;
    }
  `,
})
export class Failure {
  readonly failure = input.required<Message | undefined>();
}
