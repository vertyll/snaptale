package com.vertyll.snaptale.translation;

import java.time.Instant;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import com.vertyll.snaptale.common.Language;

import lombok.Getter;

@Getter
@Entity
@Table(name = "translation")
class TranslationEntity {

    @Id
    @Column(name = "translation_key", nullable = false, updatable = false)
    private String key;

    @Embedded
    @AttributeOverride(name = "message", column = @Column(name = "message_pl"))
    @AttributeOverride(name = "defaultMessage", column = @Column(name = "default_pl"))
    @AttributeOverride(name = "overriddenDefault", column = @Column(name = "overridden_default_pl"))
    private TranslationText pl;

    @Embedded
    @AttributeOverride(name = "message", column = @Column(name = "message_en"))
    @AttributeOverride(name = "defaultMessage", column = @Column(name = "default_en"))
    @AttributeOverride(name = "overriddenDefault", column = @Column(name = "overridden_default_en"))
    private TranslationText en;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // The constructor JPA requires; Hibernate fills the fields when it loads a row.
    @SuppressWarnings("NullAway.Init")
    protected TranslationEntity() {
    }

    TranslationEntity(String key, LocalizedText defaults, Instant now) {
        this.key = key;
        this.pl = new TranslationText(defaults.pl());
        this.en = new TranslationText(defaults.en());
        this.updatedAt = now;
    }

    TranslationText in(Language language) {
        return switch (language) {
            case PL -> pl;
            case EN -> en;
        };
    }

    LocalizedText messages() {
        return new LocalizedText(pl.getMessage(), en.getMessage());
    }

    LocalizedText defaults() {
        return new LocalizedText(pl.getDefaultMessage(), en.getDefaultMessage());
    }

    boolean isLocked() {
        return DefaultTranslations.isLocked(key);
    }

    void refreshDefaults(LocalizedText newDefaults) {
        for (Language language : Language.values()) {
            TranslationText text = in(language);
            text.refreshDefault(newDefaults.in(language));
            if (isLocked()) {
                text.reset();
            }
        }
    }

    void customize(Language language, String message, Instant now) {
        in(language).customize(message);
        this.updatedAt = now;
    }

    void reset(Language language, Instant now) {
        in(language).reset();
        this.updatedAt = now;
    }
}
