import { describe, expect, it } from 'vitest';
import { IcuPattern } from './icu-pattern';

const FORMS_IN_POLISH = 'one, few, many, other';

const formsOf = (text: string, language: string): string | null | undefined =>
  IcuPattern.parse(text, language)?.requiredPluralForms();

describe('IcuPattern', () => {
  it('refuses broken syntax and a plural without its other form', () => {
    expect(IcuPattern.parse('{count, plural, one {#}', 'pl')).toBeNull();
    expect(IcuPattern.parse('{count, plural, one {#}}', 'pl')).toBeNull();
  });

  it('names the arguments, also those inside a plural', () => {
    const pattern = IcuPattern.parse('{name}: {count, plural, one {# item of {owner}} other {# items}}', 'en');

    expect([...(pattern?.arguments() ?? [])].sort()).toEqual(['count', 'name', 'owner']);
  });

  it('asks for every plural form of the language', () => {
    expect(formsOf('{count, plural, one {#} other {#}}', 'pl')).toBe(FORMS_IN_POLISH);
    expect(formsOf('{sex, select, other {{count, plural, one {#} other {#}}}}', 'pl')).toBe(FORMS_IN_POLISH);
    expect(formsOf('{count, plural, one {#} fwe {#} other {#}}', 'en')).toBe('one, other');
    expect(formsOf('{count, plural, one {#} few {#} many {#} other {#}}', 'pl')).toBeNull();
  });

  it('lets a plural that never changes its wording have only other', () => {
    expect(formsOf('{count, plural, =0 {none} other {(#)}}', 'pl')).toBeNull();
  });
});
