import { Component } from '@angular/core';
import { UiSkeleton } from '@vertyll/ui/skeleton';

/** People, or their comments, while they load. */
@Component({
  selector: 'app-people-skeleton',
  imports: [UiSkeleton],
  template: `
    @for (row of [70, 45, 60]; track row) {
      <div><ui-skeleton shape="circle" /><ui-skeleton [style.width.%]="row" /></div>
    }
  `,
  styles: `
    :host {
      display: grid;
      gap: 1rem;
    }

    div {
      display: grid;
      grid-template-columns: auto minmax(0, 1fr);
      gap: 0.75rem;
      align-items: center;
    }
  `,
})
export class PeopleSkeleton {}
