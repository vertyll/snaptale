import { Message, messageOf } from '../core/errors/api-error';
import { Language } from '../core/i18n/language-choice';

/** What a key says in one language. */
export interface KeyTranslation {
  language: Language;
  text: string;
  default_text: string;
  /** Whether an administrator has worded it differently from the default. */
  customized: boolean;
  /** The default it was written against, once there is another; it may have been empty. */
  overridden_default: string | null;
}

export interface Translation {
  key: string;
  translations: KeyTranslation[];
  /** Nobody may word it differently: it changes only with the code. */
  locked: boolean;
}

export interface TranslationImportResult {
  updated: number;
  unchanged: number;
}

/** What is wrong with a row of a spreadsheet, as a message of the catalogue. */
export interface RejectedTranslation extends Message {
  row: number;
  key: string;
  /** None when it concerns the whole row. */
  language: string | null;
}

export const CHANGED = 'changed';
export const MISSING = 'missing';
export const OUTDATED = 'outdated';
export const SHOWN: readonly string[] = [CHANGED, MISSING, OUTDATED];

export function matching(translations: readonly Translation[], text: string, show?: string): Translation[] {
  const needle = text.trim().toLowerCase();
  return translations.filter(
    translation =>
      (show === undefined || isIn(show, translation)) &&
      [translation.key, ...translation.translations.map(each => each.text)].some(value =>
        value.toLowerCase().includes(needle),
      ),
  );
}

/** Whether it is worded differently from the default in a language at least. */
export function isCustomized({ translations }: Translation): boolean {
  return translations.some(({ customized }) => customized);
}

function isIn(show: string, translation: Translation): boolean {
  const { translations } = translation;
  switch (show) {
    case CHANGED:
      return isCustomized(translation);
    case MISSING:
      return translations.some(({ text }) => !text);
    case OUTDATED:
      return translations.some(({ overridden_default }) => overridden_default !== null);
    default:
      return true;
  }
}

/** What is wrong with each row of a spreadsheet; empty when the back end refused it for another reason. */
export function rejectionsOf(error: unknown): RejectedTranslation[] {
  const rejections: unknown = messageOf(error).args?.['rejections'];
  return Array.isArray(rejections) ? (rejections as RejectedTranslation[]) : [];
}
