package com.vertyll.snaptale.translation;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.vertyll.snaptale.common.Language;

import static java.util.Objects.requireNonNull;

/**
 * @param customized the tags of the languages an administrator has worded differently from the default
 * @param outdated those of them whose default has changed since, each with the default it was written against
 */
record TranslationResponse(
    String key,
    LocalizedText messages,
    LocalizedText defaults,
    List<String> customized,
    Map<String, String> outdated,
    boolean locked,
    Instant updatedAt
) {

    static TranslationResponse of(TranslationEntity entity) {
        return new TranslationResponse(
            entity.getKey(),
            entity.messages(),
            entity.defaults(),
            Arrays.stream(Language.values())
                .filter(language -> entity.in(language).isCustomized())
                .map(Language::tag)
                .toList(),
            Arrays.stream(Language.values())
                .filter(language -> entity.in(language).isOutdated())
                .collect(
                    Collectors
                        .toMap(Language::tag, language -> requireNonNull(entity.in(language).getOverriddenDefault()))
                ),
            entity.isLocked(),
            entity.getUpdatedAt()
        );
    }
}
