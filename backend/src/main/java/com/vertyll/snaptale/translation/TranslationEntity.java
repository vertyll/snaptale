package com.vertyll.snaptale.translation;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import com.vertyll.snaptale.common.ValidationLimits;

import lombok.Getter;

@Getter
@Entity
@Table(name = "translation")
class TranslationEntity {

    @Id
    @Column(name = "translation_key", nullable = false, updatable = false)
    private String key;

    @Column(name = "message_pl", nullable = false, length = ValidationLimits.TRANSLATION_MAX_LENGTH)
    private String messagePl;

    @Column(name = "message_en", nullable = false, length = ValidationLimits.TRANSLATION_MAX_LENGTH)
    private String messageEn;

    @Column(name = "default_pl", nullable = false, length = ValidationLimits.TRANSLATION_MAX_LENGTH)
    private String defaultPl;

    @Column(name = "default_en", nullable = false, length = ValidationLimits.TRANSLATION_MAX_LENGTH)
    private String defaultEn;

    @Column(nullable = false)
    private boolean customized;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // The constructor JPA requires; Hibernate fills the fields when it loads a row.
    @SuppressWarnings("NullAway.Init")
    protected TranslationEntity() {
    }

    TranslationEntity(String key, LocalizedText defaults, Instant now) {
        this.key = key;
        this.messagePl = defaults.pl();
        this.messageEn = defaults.en();
        this.defaultPl = defaults.pl();
        this.defaultEn = defaults.en();
        this.updatedAt = now;
    }

    LocalizedText messages() {
        return new LocalizedText(messagePl, messageEn);
    }

    LocalizedText defaults() {
        return new LocalizedText(defaultPl, defaultEn);
    }

    boolean isLocked() {
        return DefaultTranslations.isLocked(key);
    }

    void refreshDefaults(LocalizedText newDefaults) {
        LocalizedText refreshed = isLocked() ? newDefaults : messages().replacingDefaults(defaults(), newDefaults);
        this.defaultPl = newDefaults.pl();
        this.defaultEn = newDefaults.en();
        this.messagePl = refreshed.pl();
        this.messageEn = refreshed.en();
        this.customized = !refreshed.equals(newDefaults);
    }

    void customize(LocalizedText messages, Instant now) {
        this.messagePl = messages.pl();
        this.messageEn = messages.en();
        this.customized = !messages.equals(defaults());
        this.updatedAt = now;
    }

    void reset(Instant now) {
        customize(defaults(), now);
    }
}
