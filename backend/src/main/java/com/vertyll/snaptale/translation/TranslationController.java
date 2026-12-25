package com.vertyll.snaptale.translation;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/translations")
@RequiredArgsConstructor
class TranslationController {

    private final TranslationService service;
    private final ObjectMapper objectMapper;

    /** A browser asks each time whether the texts have changed, so that a changed one is not shown as it was. */
    @GetMapping("/{language}")
    ResponseEntity<CatalogueResponse> messages(@PathVariable String language) {
        Map<String, String> messages = service.messages(language);
        return ResponseEntity.ok()
            .cacheControl(CacheControl.noCache())
            .eTag(fingerprintOf(messages))
            .body(new CatalogueResponse(language, messages));
    }

    private String fingerprintOf(Map<String, String> messages) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(objectMapper.writeValueAsBytes(messages));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Every Java platform has SHA-256", e);
        }
    }
}
