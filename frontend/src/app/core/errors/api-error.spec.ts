import { HttpErrorResponse } from '@angular/common/http';
import { fieldMessagesOf, isNotFound, messageOf } from './api-error';

const failure = (status: number, error?: unknown) => new HttpErrorResponse({ status, error });

describe('messageOf', () => {
  it('is what the back end says', () => {
    const problem = { code: 'errors.video.tooLong', args: { max: 60 }, title: 'Bad Request' };

    expect(messageOf(failure(400, problem))).toEqual({ code: 'errors.video.tooLong', args: { max: 60 } });
  });

  it('is told by the status when something in front of the back end answered', () => {
    expect(messageOf(failure(413, '<html></html>')).code).toBe('errors.status.413');
    expect(messageOf(failure(502)).code).toBe('errors.status.503');
    expect(messageOf(failure(500)).code).toBe('errors.unknown');
    expect(messageOf(new Error('No network')).code).toBe('errors.unknown');
  });
});

describe('fieldMessagesOf', () => {
  it('has a message for each field that is wrong, and none otherwise', () => {
    const errors = { text: { code: 'errors.blank' } };

    expect(fieldMessagesOf(failure(400, { code: 'errors.validation', errors }))).toEqual(errors);
    expect(fieldMessagesOf(failure(500))).toEqual({});
  });
});

describe('isNotFound', () => {
  it('knows a missing thing from another failure', () => {
    expect([failure(404), failure(500), null].map(isNotFound)).toEqual([true, false, false]);
  });
});
