package com.vertyll.snaptale.translation;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.vertyll.snaptale.common.MessageKeys;
import com.vertyll.snaptale.common.ValidationLimits;

record TranslationRequest(
    @NotNull(
        message = MessageKeys.REQUIRED
    ) @Size(max = ValidationLimits.TRANSLATION_MAX_LENGTH, message = MessageKeys.TOO_LONG) String text
) {
}
