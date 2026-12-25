package com.vertyll.snaptale.translation;

import jakarta.validation.Valid;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.vertyll.snaptale.common.ListResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/translations")
@RequiredArgsConstructor
class TranslationAdminController {

    private final TranslationService service;

    @GetMapping
    ListResponse<TranslationResponse> list() {
        return new ListResponse<>(service.findAll());
    }

    @GetMapping("/export")
    ResponseEntity<byte[]> export() {
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(TranslationSpreadsheet.CONTENT_TYPE))
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment().filename(TranslationSpreadsheet.FILE_NAME).build().toString()
            )
            .body(service.exportSpreadsheet());
    }

    @PostMapping(path = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    TranslationImportResponse importSpreadsheet(@RequestParam("file") MultipartFile file) {
        return service.importSpreadsheet(file);
    }

    @PutMapping("/{key}/{language}")
    TranslationResponse customize(
        @PathVariable String key,
        @PathVariable String language,
        @Valid @RequestBody TranslationRequest request
    ) {
        return service.customize(key, language, request.text());
    }

    @DeleteMapping("/{key}/{language}")
    TranslationResponse reset(@PathVariable String key, @PathVariable String language) {
        return service.reset(key, language);
    }
}
