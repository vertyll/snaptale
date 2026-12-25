import { Message, messageOf } from '../core/errors/api-error';

export interface LocalizedText {
  pl: string;
  en: string;
}

export interface Translation {
  key: string;
  messages: LocalizedText;
  defaults: LocalizedText;
  /** Whether an administrator has worded it differently from the default. */
  customized: boolean;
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

export function matching(translations: readonly Translation[], text: string, show?: string): Translation[] {
  const needle = text.trim().toLowerCase();
  return translations.filter(
    ({ key, messages, customized }) =>
      (customized || show !== CHANGED) &&
      (!messages.pl || !messages.en || show !== MISSING) &&
      [key, messages.pl, messages.en].some(value => value.toLowerCase().includes(needle)),
  );
}

/** What is wrong with each row of a spreadsheet; empty when the back end refused it for another reason. */
export function rejectionsOf(error: unknown): RejectedTranslation[] {
  const rejections: unknown = messageOf(error).args?.['rejections'];
  return Array.isArray(rejections) ? (rejections as RejectedTranslation[]) : [];
}
