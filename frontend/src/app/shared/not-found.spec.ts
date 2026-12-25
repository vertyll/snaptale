import { TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { provideTranslateService, TranslateService } from '@ngx-translate/core';
import { NotFound } from './not-found';

describe('NotFound', () => {
  it('says that the page is missing when a route shows it', async () => {
    TestBed.configureTestingModule({
      providers: [
        provideTranslateService(),
        provideRouter([{ path: '**', component: NotFound }], withComponentInputBinding()),
      ],
    });
    const translate = TestBed.inject(TranslateService);
    translate.setTranslation('en', { 'error.notFound': 'No such page' });
    translate.use('en');

    const harness = await RouterTestingHarness.create('/nowhere');

    expect(harness.routeNativeElement?.textContent).toContain('No such page');
  });
});
