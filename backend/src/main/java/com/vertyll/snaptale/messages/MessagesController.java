package com.vertyll.snaptale.messages;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.jspecify.annotations.Nullable;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vertyll.snaptale.common.Language;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@RestController
final class MessagesController {

    private final Map<Language, Catalogue> catalogues;

    MessagesController(ObjectMapper objectMapper) {
        this.catalogues = Arrays.stream(Language.values())
            .collect(Collectors.toUnmodifiableMap(Function.identity(), language -> load(objectMapper, language)));
    }

    static String resource(Language language) {
        return "messages/" + language.tag() + ".json";
    }

    /** A browser asks each time whether the texts have changed, so that a new release is not shown with old ones. */
    @GetMapping("/api/messages")
    ResponseEntity<Map<String, String>> messages(@RequestParam(name = "lang", required = false) @Nullable String lang) {
        Catalogue catalogue = Objects.requireNonNull(catalogues.get(Language.of(lang)));
        return ResponseEntity.ok()
            .cacheControl(CacheControl.noCache())
            .eTag(catalogue.tag())
            .body(catalogue.messages());
    }

    private static Catalogue load(ObjectMapper objectMapper, Language language) {
        String resource = resource(language);
        try (InputStream input = new ClassPathResource(resource).getInputStream()) {
            byte[] content = input.readAllBytes();
            return new Catalogue(Map.copyOf(objectMapper.readValue(content, new TypeReference<Map<String, String>>() {
            })), DigestUtils.md5DigestAsHex(content));
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load " + resource, e);
        }
    }

    /**
     * The texts of a language.
     *
     * @param tag
     *     names this version of them
     */
    private record Catalogue(Map<String, String> messages, String tag) {
    }
}
