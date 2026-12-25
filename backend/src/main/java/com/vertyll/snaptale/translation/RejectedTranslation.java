package com.vertyll.snaptale.translation;

import java.util.Map;

import org.jspecify.annotations.Nullable;

/** What is wrong with a row of a spreadsheet; without a language, it concerns the whole row. */
record RejectedTranslation(int row, String key, @Nullable String language, String code, Map<String, Object> args) {
}
