package com.vertyll.snaptale.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.jspecify.annotations.Nullable;

import com.vertyll.snaptale.common.MessageKeys;
import com.vertyll.snaptale.common.Texts;
import com.vertyll.snaptale.common.ValidationLimits;

record ProfileRequest(
    @NotBlank(
        message = MessageKeys.REQUIRED
    ) @Size(max = ValidationLimits.NAME_MAX_LENGTH, message = MessageKeys.TOO_LONG) String name,
    @Nullable @Size(max = ValidationLimits.BIO_MAX_LENGTH, message = MessageKeys.TOO_LONG) String bio
) {

    ProfileRequest {
        // A patch may clear the name, which the constraint then refuses.
        name = Texts.stripped(name);
        bio = bio == null || bio.isBlank() ? null : bio.strip();
    }
}
