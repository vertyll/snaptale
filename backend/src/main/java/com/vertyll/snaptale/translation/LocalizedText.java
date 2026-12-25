package com.vertyll.snaptale.translation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import com.vertyll.snaptale.common.Language;
import com.vertyll.snaptale.common.MessageKeys;
import com.vertyll.snaptale.common.ValidationLimits;

record LocalizedText(
    @NotBlank(
        message = MessageKeys.REQUIRED
    ) @Size(max = ValidationLimits.TRANSLATION_MAX_LENGTH, message = MessageKeys.TOO_LONG) String pl,
    @NotBlank(
        message = MessageKeys.REQUIRED
    ) @Size(max = ValidationLimits.TRANSLATION_MAX_LENGTH, message = MessageKeys.TOO_LONG) String en
) {

    String in(Language language) {
        return switch (language) {
            case PL -> pl;
            case EN -> en;
        };
    }
}
