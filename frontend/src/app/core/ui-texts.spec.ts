import { TestBed } from '@angular/core/testing';
import { provideTranslateService, TranslateService } from '@ngx-translate/core';
import { UI_DIALOG_TEXTS } from '@vertyll/ui/texts';
import { uiTexts } from './ui-texts';

describe('uiTexts', () => {
  it('follow the language', () => {
    TestBed.configureTestingModule({ providers: [provideTranslateService(), uiTexts] });
    const translate = TestBed.inject(TranslateService);
    translate.setTranslation('en', { common: { close: 'Close' } });
    translate.setTranslation('pl', { common: { close: 'Zamknij' } });
    const texts = TestBed.inject(UI_DIALOG_TEXTS);

    translate.use('en');
    expect(texts().closeLabel).toBe('Close');

    translate.use('pl');
    expect(texts().closeLabel).toBe('Zamknij');
  });
});
