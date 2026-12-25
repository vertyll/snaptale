import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideTranslateService, TranslateLoader, TranslateService } from '@ngx-translate/core';
import { NEVER } from 'rxjs';
import { Translation } from './translation';
import { TranslationText } from './translation-text';

const OUTDATED: Translation = {
  key: 'account.delete',
  translations: [
    {
      language: 'pl',
      text: 'Skasuj konto',
      default_text: 'Dezaktywuj konto',
      customized: true,
      overridden_default: 'Usuń konto',
    },
    {
      language: 'en',
      text: 'Deactivate the account',
      default_text: 'Deactivate the account',
      customized: false,
      overridden_default: null,
    },
  ],
  locked: false,
};
const URL = '/api/admin/translations/account.delete/pl';

describe('TranslationText', () => {
  let fixture: ComponentFixture<TranslationText>;
  let requests: HttpTestingController;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [provideTranslateService(), provideHttpClient(), provideHttpClientTesting()],
    });
    TestBed.inject(TranslateService).setTranslation('pl', { translations: { outdated: { was: 'Było: {{text}}' } } });
    TestBed.inject(TranslateService).use('pl');
    requests = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(TranslationText);
    fixture.componentRef.setInput('translation', OUTDATED);
    fixture.componentRef.setInput('language', 'pl');
    await fixture.whenStable();
  });

  const element = (): HTMLElement => fixture.nativeElement as HTMLElement;
  const press = (label: string): void =>
    [...element().querySelectorAll('button')].find(button => button.textContent.includes(label))?.click();

  it('keeps an outdated text by saving it as it is, whatever is being typed', () => {
    expect(element().textContent).toContain('Było: Usuń konto');
    const field = element().querySelector('textarea');
    field!.value = 'Skasuj';
    field!.dispatchEvent(new Event('input'));

    press('translations.outdated.keep');

    const { request } = requests.expectOne(URL);
    expect(request.method).toBe('PUT');
    expect(request.body).toEqual({ text: 'Skasuj konto' });
  });

  it('gives an outdated text up for the new default', () => {
    press('translations.outdated.take');

    expect(requests.expectOne(URL).request.method).toBe('DELETE');
  });

  it('is saved once the back end has the text, without waiting for the catalogue', async () => {
    vi.spyOn(TestBed.inject(TranslateLoader), 'getTranslation').mockReturnValue(NEVER);
    const kept = vi.fn();
    fixture.componentInstance.kept.subscribe(kept);

    press('translations.outdated.keep');
    const saved = {
      ...OUTDATED,
      translations: OUTDATED.translations.map(each => ({ ...each, overridden_default: null })),
    };
    requests.expectOne(URL).flush(saved);
    await fixture.whenStable();

    expect(kept).toHaveBeenCalledWith(saved);
    expect(element().querySelector('[aria-busy="true"]')).toBeNull();
  });
});
