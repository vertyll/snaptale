package com.vertyll.snaptale.translation;

import java.time.Instant;

record TranslationResponse(
    String key,
    LocalizedText messages,
    LocalizedText defaults,
    boolean customized,
    boolean locked,
    Instant updatedAt
) {

    static TranslationResponse of(TranslationEntity entity) {
        return new TranslationResponse(
            entity.getKey(),
            entity.messages(),
            entity.defaults(),
            entity.isCustomized(),
            entity.isLocked(),
            entity.getUpdatedAt()
        );
    }
}
