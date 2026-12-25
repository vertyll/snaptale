import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { provideTranslateService, TranslateLoader, TranslateService } from '@ngx-translate/core';
import { Observable, of, Subject } from 'rxjs';
import { LanguageChoice } from './language-choice';

function setUp(answers: Observable<Record<string, string>>[]): void {
  TestBed.configureTestingModule({
    providers: [
      provideHttpClient(),
      provideTranslateService({
        loader: { provide: TranslateLoader, useValue: { getTranslation: () => answers.shift() } },
      }),
    ],
  });
}

describe('LanguageChoice', () => {
  it('keeps the texts on screen until the changed ones have come', () => {
    const changed = new Subject<Record<string, string>>();
    const answers: Observable<Record<string, string>>[] = [of({ save: 'Zapisz' }), changed];
    setUp(answers);
    const translate = TestBed.inject(TranslateService);
    translate.use('pl');

    TestBed.inject(LanguageChoice).reload().subscribe();
    expect(translate.instant('save')).toBe('Zapisz');

    changed.next({ save: 'Zachowaj' });
    expect(translate.instant('save')).toBe('Zachowaj');
  });

  it('stays in its language when the texts of another do not come, and can be asked again', () => {
    const lost = new Subject<Record<string, string>>();
    const answers: Observable<Record<string, string>>[] = [of({ save: 'Zapisz' }), lost, of({ save: 'Save' })];
    setUp(answers);
    const language = TestBed.inject(LanguageChoice);
    language.choose('pl').subscribe();
    const failed = vi.fn();

    language.choose('en').subscribe({ error: failed });
    lost.error(new Error('no texts'));
    expect(failed).toHaveBeenCalled();
    expect(language.current()).toBe('pl');
    expect(TestBed.inject(TranslateService).instant('save')).toBe('Zapisz');

    language.choose('en').subscribe();
    expect(language.current()).toBe('en');
    expect(TestBed.inject(TranslateService).instant('save')).toBe('Save');
  });
});
