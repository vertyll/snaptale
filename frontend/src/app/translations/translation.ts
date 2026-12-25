import { Message, messageOf } from '../core/errors/api-error';
import { Language, LANGUAGES } from '../core/i18n/language-choice';

export interface LocalizedText {
  pl: string;
  en: string;
}

export interface Translation {
  key: string;
  messages: LocalizedText;
  defaults: LocalizedText;
  /** The languages an administrator has worded differently from the default. */
  customized: Language[];
  /** Those of them whose default has changed since, each with the default it was written against. */
  outdated: Partial<LocalizedText>;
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
      [translation.key, ...Object.values(translation.messages)].some(value => value.toLowerCase().includes(needle)),
  );
}

function isIn(show: string, { messages, customized, outdated }: Translation): boolean {
  switch (show) {
    case CHANGED:
      return customized.length > 0;
    case MISSING:
      return LANGUAGES.some(language => !messages[language]);
    case OUTDATED:
      return Object.keys(outdated).length > 0;
    default:
      return true;
  }
}

/** What is wrong with each row of a spreadsheet; empty when the back end refused it for another reason. */
export function rejectionsOf(error: unknown): RejectedTranslation[] {
  const rejections: unknown = messageOf(error).args?.['rejections'];
  return Array.isArray(rejections) ? (rejections as RejectedTranslation[]) : [];
}
