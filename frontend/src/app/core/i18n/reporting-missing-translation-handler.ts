import { Injectable } from '@angular/core';
import { MissingTranslationHandler, MissingTranslationHandlerParams } from '@ngx-translate/core';

/**
 * Shows a key the current language lacks as the key itself, and reports it once, so the gap is seen and named rather
 * than filled in from another language.
 */
@Injectable()
export class ReportingMissingTranslationHandler implements MissingTranslationHandler {
  private readonly reported = new Set<string>();

  handle(params: MissingTranslationHandlerParams): string {
    const language = params.translateService.getCurrentLang();
    const missing = `${language}:${params.key}`;
    if (!this.reported.has(missing)) {
      this.reported.add(missing);
      console.warn(`The ${language} catalogue has no translation for "${params.key}"`);
    }
    return params.key;
  }
}
