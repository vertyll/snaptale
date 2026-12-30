package com.vertyll.snaptale.translation;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;

import com.vertyll.snaptale.IntegrationTest;
import com.vertyll.snaptale.TestUsers;
import com.vertyll.snaptale.TestUsers.TestUser;
import com.vertyll.snaptale.common.ErrorCode;
import com.vertyll.snaptale.common.Language;
import com.vertyll.snaptale.common.MessageKeys;
import com.vertyll.snaptale.translation.TranslationResponse.KeyTranslation;

import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static com.vertyll.snaptale.TestUsers.asAdministrator;

@IntegrationTest
class TranslationsIT {

    private static final String SAVE = "common.save";
    private static final String TERMS = "legal.terms.p1";

    @Autowired
    MockMvc mvc;

    @Autowired
    TestUsers users;

    @Autowired
    TranslationService service;

    @Autowired
    TranslationRepository repository;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    Clock clock;

    private TestUser administrator;

    @BeforeEach
    void signIn() {
        administrator = users.create("Administratorka");
    }

    @AfterEach
    void restoreTheDefaults() {
        repository.deleteAll();
        service.synchronize(DefaultTranslations.load(objectMapper));
    }

    @Test
    void theTextsAreSentAgainOnlyOnceTheyHaveChanged() throws Exception {
        String before = mvc.perform(get("/translations/pl")).andReturn().getResponse().getHeader(HttpHeaders.ETAG);
        assertThat(before).isNotNull();
        mvc.perform(get("/translations/pl").header(HttpHeaders.IF_NONE_MATCH, before))
            .andExpect(status().isNotModified());

        mvc.perform(change(SAVE, "pl", "Zachowaj")).andExpect(status().isOk());

        mvc.perform(get("/translations/pl").header(HttpHeaders.IF_NONE_MATCH, before))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-cache"))
            .andExpect(jsonPath("$.entries['common.save']").value("Zachowaj"));
    }

    @Test
    void aLanguageSnapTaleDoesNotHaveIsNotFound() throws Exception {
        mvc.perform(get("/translations/de"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value(ErrorCode.TRANSLATION_LANGUAGE_NOT_FOUND.key()));
    }

    @Test
    void aChangedTextGoesBackToItsDefault() throws Exception {
        mvc.perform(change(SAVE, "pl", " Zachowaj "))
            .andExpect(jsonPath("$.translations[0].customized").value(true))
            .andExpect(jsonPath("$.translations[0].text").value("Zachowaj"))
            .andExpect(jsonPath("$.translations[0].language").value("pl"))
            .andExpect(jsonPath("$.translations[0].text").value("Zachowaj"))
            .andExpect(jsonPath("$.translations[0].default_text").value("Zapisz"));

        mvc.perform(reset(SAVE, "pl"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.translations[0].customized").value(false));

        mvc.perform(get("/translations/pl")).andExpect(jsonPath("$.entries['common.save']").value("Zapisz"));
    }

    @Test
    void aLockedTextIsChangedByNobody() throws Exception {
        mvc.perform(change(TERMS, "pl", "Inny regulamin"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value(ErrorCode.TRANSLATION_LOCKED.key()));
        mvc.perform(reset(TERMS, "pl")).andExpect(status().isConflict());
    }

    @Test
    void aTextMustBeAnIcuMessageWithTheVariablesOfItsDefault() throws Exception {
        mvc.perform(change(SAVE, "pl", "{"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value(ErrorCode.TRANSLATION_INVALID.key()))
            .andExpect(jsonPath("$.args.language").value("pl"));
        mvc.perform(change(SAVE, "en", "Save {name}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value(ErrorCode.TRANSLATION_UNKNOWN_PLACEHOLDERS.key()))
            .andExpect(jsonPath("$.args.placeholders").value("name"));
        mvc.perform(change(SAVE, "pl", "{n, plural, one {#} other {#}}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value(ErrorCode.TRANSLATION_PLURAL_FORMS.key()))
            .andExpect(jsonPath("$.args.forms").value("one, few, many, other"));
        mvc.perform(change(SAVE, "pl", " "))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value(ErrorCode.TRANSLATION_EMPTY.key()));
        mvc.perform(change("no.such.key", "pl", "Tak")).andExpect(status().isNotFound());
    }

    @Test
    void aNewReleaseBringsItsDefaultsAndKeepsWhatWasChanged() throws Exception {
        mvc.perform(change(SAVE, "pl", "Zachowaj")).andExpect(status().isOk());

        service.synchronize(
            Map.of(SAVE, new LocalizedText("Zapisz to", "Save it"), "new.key", new LocalizedText("Nowy", "New"))
        );

        assertThat(service.findAll()).extracting(TranslationResponse::key).containsExactly(SAVE, "new.key");
        assertThat(service.messages("pl")).containsEntry(SAVE, "Zachowaj").containsEntry("new.key", "Nowy");
        assertThat(service.findAll().getFirst().translations().get(1).defaultText()).isEqualTo("Save it");
    }

    @Test
    void anOverrideIsOutdatedOnceItsDefaultHasChangedUntilItIsKeptOrGivenUp() throws Exception {
        mvc.perform(change(SAVE, "pl", "Zachowaj"))
            .andExpect(jsonPath("$.translations[0].overridden_default").isEmpty());

        service.synchronize(Map.of(SAVE, new LocalizedText("Zapisz zmiany", "Save changes")));

        assertThat(service.findAll().getFirst().translations()).containsExactly(
            new KeyTranslation(Language.PL, "Zachowaj", "Zapisz zmiany", true, "Zapisz"),
            new KeyTranslation(Language.EN, "Save changes", "Save changes", false, null)
        );

        mvc.perform(change(SAVE, "pl", "Zachowaj"))
            .andExpect(jsonPath("$.translations[0].overridden_default").isEmpty())
            .andExpect(jsonPath("$.translations[0].customized").value(true));

        service.synchronize(Map.of(SAVE, new LocalizedText("Zachowaj", "Save changes")));
        assertThat(service.findAll().getFirst().translations()).noneMatch(KeyTranslation::customized);
    }

    @Test
    void aTextShippedInOneLanguageIsFilledInByTheAdministrator() throws Exception {
        String key = "new.key";
        service.synchronize(Map.of(key, new LocalizedText("", "Hi {name}")));
        assertThat(service.messages("pl")).isEmpty();
        assertThat(service.messages("en")).containsKey(key);

        mvc.perform(change(key, "pl", "Cześć {imie}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value(ErrorCode.TRANSLATION_UNKNOWN_PLACEHOLDERS.key()));
        mvc.perform(change(key, "pl", "Cześć {name}")).andExpect(status().isOk());
        service.synchronize(Map.of(key, new LocalizedText("", "Hello {name}")));

        assertThat(service.messages("pl")).containsEntry(key, "Cześć {name}");
        assertThat(service.messages("en")).containsEntry(key, "Hello {name}");
    }

    @Test
    void aTextThatBecomesLockedLosesItsChange() {
        LocalizedText defaults = new LocalizedText("Regulamin", "Terms");
        TranslationEntity terms = new TranslationEntity(TERMS, defaults, Instant.now(clock));
        terms.customize(Language.PL, "Inny", Instant.now(clock));

        terms.refreshDefaults(defaults);

        assertThat(terms.messages()).isEqualTo(defaults);
        assertThat(TranslationResponse.of(terms).translations()).noneMatch(KeyTranslation::customized);
    }

    @Test
    void anImportSavesTheWholeFileOrNothing() throws Exception {
        String[] header = {
            "key",
            "pl",
            "en"
        };
        String[] keep = {
            SAVE,
            "Zachowaj",
            "Keep"
        };
        String[] terms = {
            TERMS,
            "Inny regulamin",
            "Other terms"
        };

        mvc.perform(importFile(TranslationSpreadsheetTest.sheet(header, keep, terms)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value(ErrorCode.TRANSLATION_IMPORT_REJECTED.key()))
            .andExpect(jsonPath("$.args.count").value(2))
            .andExpect(jsonPath("$.args.rejections[0].row").value(3))
            .andExpect(jsonPath("$.args.rejections[0].key").value(TERMS))
            .andExpect(jsonPath("$.args.rejections[0].language").value("pl"))
            .andExpect(jsonPath("$.args.rejections[0].code").value(MessageKeys.TRANSLATION_IMPORT_LOCKED_KEY));
        mvc.perform(get("/translations/pl")).andExpect(jsonPath("$.entries['common.save']").value("Zapisz"));

        mvc.perform(importFile(TranslationSpreadsheetTest.sheet(header, keep)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.updated").value(1))
            .andExpect(jsonPath("$.unchanged").value(0));
        mvc.perform(get("/translations/pl")).andExpect(jsonPath("$.entries['common.save']").value("Zachowaj"));
    }

    @Test
    void anExportedFileIsImportedWithoutAChange() throws Exception {
        byte[] exported = mvc.perform(get("/admin/translations/export").with(asAdministrator(administrator)))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.CONTENT_TYPE, TranslationSpreadsheet.CONTENT_TYPE))
            .andReturn()
            .getResponse()
            .getContentAsByteArray();

        mvc.perform(importFile(exported)).andExpect(status().isOk()).andExpect(jsonPath("$.updated").value(0));
    }

    private RequestBuilder importFile(byte[] content) {
        return multipart("/admin/translations/imports")
            .file(new MockMultipartFile("file", "translations.xlsx", TranslationSpreadsheet.CONTENT_TYPE, content))
            .with(asAdministrator(administrator))
            .with(csrf());
    }

    private RequestBuilder change(String key, String language, String text) {
        return put("/admin/translations/{key}/{language}", key, language).with(asAdministrator(administrator))
            .with(csrf())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(new TranslationRequest(text)));
    }

    private RequestBuilder reset(String key, String language) {
        return delete("/admin/translations/{key}/{language}", key, language).with(asAdministrator(administrator))
            .with(csrf());
    }
}
