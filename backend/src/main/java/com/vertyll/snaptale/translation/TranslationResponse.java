package com.vertyll.snaptale.translation;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.vertyll.snaptale.common.Language;

record TranslationResponse(String key, List<KeyTranslation> translations, boolean locked, Instant updatedAt) {

    static TranslationResponse of(TranslationEntity entity) {
        return new TranslationResponse(
            entity.getKey(),
            Arrays.stream(Language.values()).map(language -> KeyTranslation.of(entity, language)).toList(),
            entity.isLocked(),
            entity.getUpdatedAt()
        );
    }

    /**
     * What a key says in one language.
     *
     * @param customized whether an administrator has worded it differently from the default
     * @param overriddenDefault the default it was written against, once there is another; it may have been empty
     */
    record KeyTranslation(
        Language language,
        String text,
        String defaultText,
        boolean customized,
        @Nullable String overriddenDefault
    ) {

        static KeyTranslation of(TranslationEntity entity, Language language) {
            return new KeyTranslation(
                language,
                entity.messages().in(language),
                entity.defaults().in(language),
                entity.in(language).isCustomized(),
                entity.in(language).isOutdated() ? entity.in(language).getOverriddenDefault() : null
            );
        }
    }
}
