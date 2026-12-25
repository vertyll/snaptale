package com.vertyll.snaptale.translation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.vertyll.snaptale.common.MessageKeys;

record TranslationRequest(@NotNull(message = MessageKeys.REQUIRED) @Valid LocalizedText messages) {
}
