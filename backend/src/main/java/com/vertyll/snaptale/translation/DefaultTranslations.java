package com.vertyll.snaptale.translation;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import org.springframework.core.io.ClassPathResource;

import com.vertyll.snaptale.common.Language;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

final class DefaultTranslations {

    private static final TypeReference<Map<String, String>> MESSAGES = new TypeReference<>() {
    };

    /** The terms and the privacy policy, whose wording and date change only together, in the code. */
    private static final String LEGAL_TEXTS = "legal.";

    private DefaultTranslations() {
    }

    /** Whether nobody may word the text differently, not even an administrator. */
    static boolean isLocked(String key) {
        return key.startsWith(LEGAL_TEXTS);
    }

    static Map<String, LocalizedText> load(ObjectMapper mapper) {
        Map<String, String> polish = read(mapper, Language.PL);
        Map<String, String> english = read(mapper, Language.EN);
        Set<String> keys = new TreeSet<>(polish.keySet());
        keys.addAll(english.keySet());
        Map<String, LocalizedText> translations = new TreeMap<>();
        for (String key : keys) {
            LocalizedText text = new LocalizedText(polish.getOrDefault(key, ""), english.getOrDefault(key, ""));
            requireValid(key, text);
            translations.put(key, text);
        }
        return translations;
    }

    private static void requireValid(String key, LocalizedText text) {
        if (Arrays.stream(Language.values()).noneMatch(text::has)) {
            throw new IllegalStateException("No text for " + key);
        }
        for (Language language : Language.values()) {
            if (!IcuMessages.isValid(text.in(language))
                    || IcuMessages.requiredPluralForms(language.tag(), text.in(language)).isPresent()) {
                throw new IllegalStateException("Invalid ICU message " + key + " (" + language.tag() + ")");
            }
        }
    }

    private static Map<String, String> read(ObjectMapper mapper, Language language) {
        ClassPathResource resource = new ClassPathResource("messages/" + language.tag() + ".json");
        try (InputStream input = resource.getInputStream()) {
            return mapper.readValue(input, MESSAGES);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load " + resource.getPath(), e);
        }
    }
}
