import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ErrorMessages } from '../core/errors/error-messages';
import { KeycloakPages } from '../core/keycloak';
import { Session } from '../core/session/session';
import { People } from './people';

const ada = { id: '2', name: 'Ada', avatar_url: null };

describe('People', () => {
  const signIn = vi.fn();
  const showError = vi.fn();

  function create(signedIn: boolean) {
    signIn.mockClear();
    showError.mockClear();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: KeycloakPages, useValue: { signIn } },
        { provide: ErrorMessages, useValue: { show: showError } },
      ],
    });
    const http = TestBed.inject(HttpTestingController);
    if (signedIn) {
      TestBed.inject(Session).load().subscribe();
      http.expectOne('/api/me').flush({ user: { id: '1', name: 'Nora' } });
    }
    return { http, people: TestBed.inject(People) };
  }

  it('shows at once that a person is followed', () => {
    const { http, people } = create(true);
    people.follow(ada, true);

    expect(people.isFollowed(ada.id, false)).toBe(true);
    expect(people.followed()?.items()).toEqual([ada]);
    expect(people.revision()).toBe(0);

    http.expectOne({ method: 'PUT', url: '/api/me/following/2' }).flush(null);
    expect(people.revision()).toBe(1);
  });

  it('goes back when the back end refuses', () => {
    const { http, people } = create(true);
    people.follow(ada, true);
    http.expectOne('/api/me/following/2').flush(null, { status: 503, statusText: 'Service Unavailable' });

    expect(people.isFollowed(ada.id, false)).toBe(false);
    expect(people.followed()?.items()).toEqual([]);
    expect(showError).toHaveBeenCalledOnce();
  });

  it('sends a signed-out person to sign in', () => {
    const { http, people } = create(false);
    people.follow(ada, true);

    http.expectNone('/api/me/following/2');
    expect(signIn).toHaveBeenCalledOnce();
    expect(people.isFollowed(ada.id, false)).toBe(false);
  });
});
