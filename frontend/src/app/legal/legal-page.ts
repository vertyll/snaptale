import { Component, computed, input } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { UiPageHeader } from '@vertyll/ui/layout';
import { UiHeading, UiLink } from '@vertyll/ui/typography';
import { EmailLinksPipe } from './email-links';

export type LegalDocument = 'terms' | 'privacy';

/** How many sections each document has: a heading and a paragraph, `h<n>` and `p<n>` of it in the catalogue. */
const SECTIONS: Record<LegalDocument, number> = { terms: 5, privacy: 8 };

@Component({
  selector: 'app-legal-page',
  imports: [EmailLinksPipe, TranslatePipe, UiHeading, UiLink, UiPageHeader],
  templateUrl: './legal-page.html',
  styleUrl: './legal-page.css',
})
export class LegalPage {
  /** Which document it is, from the route. */
  readonly document = input.required<LegalDocument>();

  protected readonly key = computed(() => `legal.${this.document()}`);
  protected readonly sections = computed(() =>
    Array.from({ length: SECTIONS[this.document()] }, (_, index) => index + 1),
  );
}
