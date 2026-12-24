import { splitEmails } from './email-links';

describe('splitEmails', () => {
  it('cuts a text at the addresses in it, without the punctuation after them', () => {
    expect(splitEmails('Write to me@example.com. Or @me.')).toEqual([
      { kind: 'text', text: 'Write to ', at: 0 },
      { kind: 'email', email: 'me@example.com', at: 9 },
      { kind: 'text', text: '. Or @me.', at: 23 },
    ]);
  });
});
