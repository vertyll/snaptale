package com.vertyll.snaptale.translation;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.jspecify.annotations.Nullable;

import com.vertyll.snaptale.common.ValidationLimits;

import lombok.Getter;

/** What one key says in one language, and the default an administrator's wording was written against. */
@Getter
@Embeddable
class TranslationText {

    @Column(nullable = false, length = ValidationLimits.TRANSLATION_MAX_LENGTH)
    private String message;

    @Column(nullable = false, length = ValidationLimits.TRANSLATION_MAX_LENGTH)
    private String defaultMessage;

    /** None while the text follows its default. */
    @Column(length = ValidationLimits.TRANSLATION_MAX_LENGTH)
    private @Nullable String overriddenDefault;

    // The constructor JPA requires; Hibernate fills the fields when it loads a row.
    @SuppressWarnings("NullAway.Init")
    protected TranslationText() {
    }

    TranslationText(String defaultMessage) {
        this.message = defaultMessage;
        this.defaultMessage = defaultMessage;
    }

    boolean isCustomized() {
        return overriddenDefault != null;
    }

    /** Whether the default has changed since the text was worded differently from it. */
    boolean isOutdated() {
        return overriddenDefault != null && !overriddenDefault.equals(defaultMessage);
    }

    void customize(String newMessage) {
        this.message = newMessage;
        this.overriddenDefault = newMessage.equals(defaultMessage) ? null : defaultMessage;
    }

    void reset() {
        customize(defaultMessage);
    }

    void refreshDefault(String newDefault) {
        this.defaultMessage = newDefault;
        if (!isCustomized() || message.equals(newDefault)) {
            reset();
        }
    }
}
