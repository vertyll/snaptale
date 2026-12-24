import { IcuMessageCompiler } from './icu-message-compiler';

describe('IcuMessageCompiler', () => {
  const compiler = new IcuMessageCompiler();

  it('puts the arguments in, in the plural of the language', () => {
    const likes = compiler.compile('{count, plural, one {# film} few {# filmy} other {# filmów}}', 'pl');

    expect([1, 3, 5].map(count => likes({ count }))).toEqual(['1 film', '3 filmy', '5 filmów']);
  });

  it('shows a message that cannot be read as it is written, and reports it once', () => {
    const report = vi.spyOn(console, 'error').mockImplementation(() => undefined);
    const broken = compiler.compile('{count, plural', 'en');

    expect([broken({ count: 1 }), broken({ count: 2 })]).toEqual(['{count, plural', '{count, plural']);
    expect(report).toHaveBeenCalledOnce();
  });
});
