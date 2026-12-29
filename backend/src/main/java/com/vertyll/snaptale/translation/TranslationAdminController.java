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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@Tag(name = "Translation administration", description = "Changing the texts of the interface")
@RequestMapping("/admin/translations")
@RequiredArgsConstructor
class TranslationAdminController {

    private final TranslationService service;

    @GetMapping
    @Operation(summary = "Get the translations")
    ListResponse<TranslationResponse> list() {
        return new ListResponse<>(service.findAll());
    }

    @GetMapping("/export")
    @Operation(summary = "Export the translations as a spreadsheet")
    ResponseEntity<byte[]> export() {
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(TranslationSpreadsheet.CONTENT_TYPE))
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment().filename(TranslationSpreadsheet.FILE_NAME).build().toString()
            )
            .body(service.exportSpreadsheet());
    }

    @PostMapping(path = "/imports", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Import the translations of a spreadsheet")
    TranslationImportResponse importSpreadsheet(@RequestParam("file") MultipartFile file) {
        return service.importSpreadsheet(file);
    }

    @PutMapping("/{key}/{language}")
    @Operation(summary = "Replace the text of a key in one language")
    @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "409", description = "The text cannot be changed.")
    TranslationResponse customize(
        @PathVariable String key,
        @PathVariable String language,
        @Valid @RequestBody TranslationRequest request
    ) {
        return service.customize(key, language, request.text().strip());
    }

    @DeleteMapping("/{key}/{language}")
    @Operation(summary = "Restore the default text of a key in one language")
    @ApiResponse(responseCode = "200", description = "OK", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "409", description = "The text cannot be changed.")
    TranslationResponse reset(@PathVariable String key, @PathVariable String language) {
        return service.reset(key, language);
    }
}
