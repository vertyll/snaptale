import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { provideTranslateService, TranslateLoader, TranslateService } from '@ngx-translate/core';
import { Observable, of, Subject } from 'rxjs';
import { LanguageChoice } from './language-choice';

describe('LanguageChoice', () => {
  it('keeps the texts on screen until the changed ones have come', () => {
    const changed = new Subject<Record<string, string>>();
    const answers: Observable<Record<string, string>>[] = [of({ save: 'Zapisz' }), changed];
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideTranslateService({
          loader: { provide: TranslateLoader, useValue: { getTranslation: () => answers.shift() } },
        }),
      ],
    });
    const translate = TestBed.inject(TranslateService);
    translate.use('pl');

    TestBed.inject(LanguageChoice).reload().subscribe();
    expect(translate.instant('save')).toBe('Zapisz');

    changed.next({ save: 'Zachowaj' });
    expect(translate.instant('save')).toBe('Zachowaj');
  });
});
