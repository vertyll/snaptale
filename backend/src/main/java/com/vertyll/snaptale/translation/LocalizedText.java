package com.vertyll.snaptale.translation;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.vertyll.snaptale.common.Language;
import com.vertyll.snaptale.common.MessageKeys;
import com.vertyll.snaptale.common.ValidationLimits;

/** A text in each language; an empty one is missing, and readers see its key until somebody fills it in. */
record LocalizedText(
    @NotNull(
        message = MessageKeys.REQUIRED
    ) @Size(max = ValidationLimits.TRANSLATION_MAX_LENGTH, message = MessageKeys.TOO_LONG) String pl,
    @NotNull(
        message = MessageKeys.REQUIRED
    ) @Size(max = ValidationLimits.TRANSLATION_MAX_LENGTH, message = MessageKeys.TOO_LONG) String en
) {

    String in(Language language) {
        return switch (language) {
            case PL -> pl;
            case EN -> en;
        };
    }

    boolean has(Language language) {
        return !in(language).isBlank();
    }

    /** The code fills in the same ones whatever the language, so those of both are known in each. */
    Set<String> placeholders() {
        return Arrays.stream(Language.values())
            .flatMap(language -> IcuMessages.placeholders(in(language)).stream())
            .collect(Collectors.toUnmodifiableSet());
    }

    LocalizedText replacingDefaults(LocalizedText oldDefaults, LocalizedText newDefaults) {
        return new LocalizedText(
            pl.equals(oldDefaults.pl) ? newDefaults.pl : pl,
            en.equals(oldDefaults.en) ? newDefaults.en : en
        );
    }
}
