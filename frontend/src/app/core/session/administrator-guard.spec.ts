import { Location } from '@angular/common';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { KeycloakPages } from '../keycloak';
import { administratorGuard } from './administrator-guard';
import { Session } from './session';

@Component({ selector: 'app-texts', template: 'The texts' })
class Texts {}

@Component({ selector: 'app-refusal', template: 'No access' })
class Refusal {}

describe('administratorGuard', () => {
  const signIn = vi.fn();

  async function open(user: object | null, administrator: boolean): Promise<string | null | undefined> {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([
          { path: 'translations', component: Texts, canActivate: [administratorGuard] },
          { path: 'forbidden', component: Refusal },
        ]),
        { provide: KeycloakPages, useValue: { signIn } },
      ],
    });
    TestBed.inject(Session).load().subscribe();
    TestBed.inject(HttpTestingController).expectOne('/api/me').flush({ user, administrator });
    const harness = await RouterTestingHarness.create();
    await harness.navigateByUrl('/translations');
    return harness.routeNativeElement?.textContent;
  }

  beforeEach(() => signIn.mockClear());

  it('opens the page to an administrator', async () => {
    expect(await open({ id: 1 }, true)).toBe('The texts');
  });

  it('says at the same address that the page is not for anyone else', async () => {
    expect(await open({ id: 1 }, false)).toBe('No access');
    expect(TestBed.inject(Location).path()).not.toContain('forbidden');
    expect(signIn).not.toHaveBeenCalled();
  });

  it('sends a signed-out person to sign in and back to the page', async () => {
    expect(await open(null, false)).toBeUndefined();
    expect(signIn).toHaveBeenCalledWith('/translations');
  });
});
