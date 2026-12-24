import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { KeycloakPages } from '../keycloak';
import { sessionInterceptor } from './session-interceptor';

describe('sessionInterceptor', () => {
  it('sends the person to sign in once the session has ended, and for no other failure', () => {
    const signIn = vi.fn();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([sessionInterceptor])),
        provideHttpClientTesting(),
        { provide: KeycloakPages, useValue: { signIn } },
      ],
    });
    const failed: number[] = [];
    const answer = (status: number) => {
      TestBed.inject(HttpClient)
        .get('/api/me/feed')
        .subscribe({ error: ({ status }: { status: number }) => failed.push(status) });
      TestBed.inject(HttpTestingController).expectOne('/api/me/feed').flush(null, { status, statusText: 'Failed' });
    };

    answer(403);
    expect(signIn).not.toHaveBeenCalled();
    answer(401);
    expect(signIn).toHaveBeenCalledOnce();
    expect(failed).toEqual([403, 401]);
  });
});
