import { HandlePipe } from './handle';

describe('HandlePipe', () => {
  it('writes a name in one word, in lower case', () => {
    expect(new HandlePipe().transform('Ada  Lovelace')).toBe('@adalovelace');
  });
});
