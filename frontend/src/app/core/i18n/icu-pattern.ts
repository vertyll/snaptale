import { IntlMessageFormat } from 'intl-messageformat';

type IcuElement = ReturnType<IntlMessageFormat['getAst']>[number];

/** The number FormatJS gives a run of plain text, which holds no argument. */
const LITERAL = 0;

/** An ICU message as an administrator types it, read by the parser that also renders it. */
export class IcuPattern {
  private constructor(
    private readonly elements: readonly IcuElement[],
    private readonly language: string,
  ) {}

  /** The pattern, or `null` when it does not parse. */
  static parse(text: string, language: string): IcuPattern | null {
    try {
      return new IcuPattern(new IntlMessageFormat(text, language, undefined, { ignoreTag: true }).getAst(), language);
    } catch {
      return null;
    }
  }

  /** The names of its arguments, also of those inside a plural. */
  arguments(): Set<string> {
    return new Set(
      withNested(this.elements).flatMap(element =>
        element.type !== LITERAL && 'value' in element ? [String(element.value)] : [],
      ),
    );
  }

  /**
   * The forms a plural must have, when it has others, such as `few` without `many` in Polish, or `null` when every
   * plural is right. A plural of `other` alone is right too: its wording does not depend on the number.
   */
  requiredPluralForms(): string | null {
    for (const element of withNested(this.elements)) {
      if ('pluralType' in element) {
        const rules = new Intl.PluralRules(this.language, { type: element.pluralType });
        const required = rules.resolvedOptions().pluralCategories;
        const used = Object.keys(element.options).filter(form => !form.startsWith('='));
        if (!isSame(used, ['other']) && !isSame(used, required)) {
          return PLURAL_FORMS.filter(form => required.includes(form)).join(', ');
        }
      }
    }
    return null;
  }
}

const PLURAL_FORMS: readonly Intl.LDMLPluralRule[] = ['zero', 'one', 'two', 'few', 'many', 'other'];

function withNested(elements: readonly IcuElement[]): readonly IcuElement[] {
  return elements.flatMap(element =>
    'options' in element
      ? [element, ...Object.values(element.options).flatMap(option => withNested(option.value))]
      : [element],
  );
}

function isSame(forms: readonly string[], others: readonly string[]): boolean {
  return forms.length === others.length && forms.every(form => others.includes(form));
}
