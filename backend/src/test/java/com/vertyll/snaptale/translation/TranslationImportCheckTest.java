package com.vertyll.snaptale.translation;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.vertyll.snaptale.common.MessageKeys;
import com.vertyll.snaptale.common.ValidationLimits;

import static org.assertj.core.api.Assertions.assertThat;

class TranslationImportCheckTest {
    private static final String GREETING = "greeting";
    private static final String TERMS = "legal.terms.p1";
    private static final LocalizedText GREETING_DEFAULTS = new LocalizedText("Witaj {name}", "Hello {name}");
    private static final LocalizedText TERMS_DEFAULTS = new LocalizedText("Regulamin", "Terms");
    private static final Map<String, TranslationEntity> CATALOG = Map.of(
        GREETING,
        new TranslationEntity(GREETING, GREETING_DEFAULTS, Instant.EPOCH),
        TERMS,
        new TranslationEntity(TERMS, TERMS_DEFAULTS, Instant.EPOCH)
    );

    @Test
    void aFileThatIsRightHasNothingToReject() {
        assertThat(
            rejections(
                new TranslationRow(2, GREETING, new LocalizedText("Cześć {name}", "Hi {name}")),
                new TranslationRow(3, TERMS, TERMS_DEFAULTS)
            )
        ).isEmpty();
    }

    @Test
    void everythingThatIsWrongIsListedWithItsRowKeyAndLanguage() {
        assertThat(
            rejections(
                new TranslationRow(
                    2,
                    GREETING,
                    new LocalizedText("Cześć {name", "{name, plural, one {#} few {#}  other {#}}")
                ),
                new TranslationRow(3, TERMS, new LocalizedText("Inny regulamin", "Terms")),
                new TranslationRow(4, "no.such.key", new LocalizedText("Nowy", "New")),
                new TranslationRow(5, GREETING, GREETING_DEFAULTS)
            )
        ).containsExactly(
            new RejectedTranslation(2, GREETING, "pl", MessageKeys.TRANSLATION_IMPORT_INVALID_MESSAGE, Map.of()),
            new RejectedTranslation(
                2,
                GREETING,
                "en",
                MessageKeys.TRANSLATION_IMPORT_PLURAL_FORMS,
                Map.of("forms", "one, other")
            ),
            new RejectedTranslation(3, TERMS, "pl", MessageKeys.TRANSLATION_IMPORT_LOCKED_KEY, Map.of()),
            new RejectedTranslation(4, "no.such.key", null, MessageKeys.TRANSLATION_IMPORT_UNKNOWN_KEY, Map.of()),
            new RejectedTranslation(5, GREETING, null, MessageKeys.TRANSLATION_IMPORT_DUPLICATE_KEY, Map.of())
        );
    }

    @Test
    void aMissingATooLongAndAMisspelledTextAreRejected() {
        String tooLong = "a".repeat(ValidationLimits.TRANSLATION_MAX_LENGTH + 1);

        assertThat(rejections(new TranslationRow(2, GREETING, new LocalizedText("", tooLong)))).containsExactly(
            new RejectedTranslation(2, GREETING, "pl", MessageKeys.TRANSLATION_IMPORT_EMPTY_MESSAGE, Map.of()),
            new RejectedTranslation(
                2,
                GREETING,
                "en",
                MessageKeys.TRANSLATION_IMPORT_TOO_LONG,
                Map.of("max", ValidationLimits.TRANSLATION_MAX_LENGTH)
            )
        );
        assertThat(rejections(new TranslationRow(2, GREETING, new LocalizedText("Witaj {nmae}", "Hello {name}"))))
            .containsExactly(
                new RejectedTranslation(
                    2,
                    GREETING,
                    "pl",
                    MessageKeys.TRANSLATION_IMPORT_UNKNOWN_PLACEHOLDERS,
                    Map.of("placeholders", "nmae")
                )
            );
    }

    @Test
    void aTextWithoutADefaultMayBeFilledInOrLeftEmpty() {
        TranslationEntity bye = new TranslationEntity("bye", new LocalizedText("", "Bye {name}"), Instant.EPOCH);
        Map<String, TranslationEntity> catalog = Map.of("bye", bye);

        assertThat(rejections(catalog, new LocalizedText("", "Bye {name}"))).isEmpty();
        assertThat(rejections(catalog, new LocalizedText("Pa {name}", "Bye {name}"))).isEmpty();
        assertThat(rejections(catalog, new LocalizedText("Pa {imie}", "Bye {name}")))
            .extracting(RejectedTranslation::code)
            .containsExactly(MessageKeys.TRANSLATION_IMPORT_UNKNOWN_PLACEHOLDERS);
    }

    private static List<RejectedTranslation> rejections(Map<String, TranslationEntity> catalog, LocalizedText text) {
        return TranslationImportCheck.rejections(List.of(new TranslationRow(2, "bye", text)), catalog);
    }

    private static List<RejectedTranslation> rejections(TranslationRow... rows) {
        return TranslationImportCheck.rejections(List.of(rows), CATALOG);
    }
}
