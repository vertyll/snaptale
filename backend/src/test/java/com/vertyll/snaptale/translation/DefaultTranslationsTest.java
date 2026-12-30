package com.vertyll.snaptale.translation;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import jakarta.validation.Constraint;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.annotation.AnnotationUtils;

import com.vertyll.snaptale.common.ErrorCode;
import com.vertyll.snaptale.common.Language;
import com.vertyll.snaptale.common.MessageKeys;
import com.vertyll.snaptale.common.ValidationLimits;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;

import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;

class DefaultTranslationsTest {

    @Test
    void everyMessageKeyHasAText() throws IllegalAccessException {
        assertThat(translations().keySet()).containsAll(messageKeys());
    }

    @Test
    void everyConstraintMessageIsAMessageKey() {
        assertThat(constraintMessages()).contains(MessageKeys.REQUIRED).isSubsetOf(translations().keySet());
    }

    @Test
    void everyTextFitsWhereItIsKept() {
        assertThat(translations().values()).allSatisfy(text -> {
            assertThat(text.pl()).hasSizeLessThanOrEqualTo(ValidationLimits.TRANSLATION_MAX_LENGTH);
            assertThat(text.en()).hasSizeLessThanOrEqualTo(ValidationLimits.TRANSLATION_MAX_LENGTH);
        });
    }

    @Test
    void onlyTheTermsAndThePrivacyPolicyAreLocked() {
        assertThat(translations().keySet().stream().filter(DefaultTranslations::isLocked))
            .contains("legal.terms.p1", "legal.terms.lastModified", "legal.privacy.p1", "legal.privacy.lastModified")
            .allMatch(key -> key.startsWith("legal."));
    }

    @Test
    void aTextNobodyMayChangeIsInEveryLanguage() {
        assertThat(translations()).allSatisfy(
            (
                key,
                text
            ) -> assertThat(!DefaultTranslations.isLocked(key) || (text.has(Language.PL) && text.has(Language.EN)))
                .as(key)
                .isTrue()
        );
    }

    private static Set<String> constraintMessages() {
        Set<String> constraintMessages = new TreeSet<>();
        for (JavaClass javaClass : new ClassFileImporter().withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages("com.vertyll.snaptale")) {
            if (isConfigurationProperties(javaClass)) {
                continue;
            }
            for (Field field : javaClass.reflect().getDeclaredFields()) {
                for (Annotation annotation : annotations(field).toList()) {
                    if (annotation.annotationType().isAnnotationPresent(Constraint.class)) {
                        constraintMessages.add((String) AnnotationUtils.getValue(annotation, "message"));
                    }
                }
            }
        }
        return constraintMessages;
    }

    private static Set<String> messageKeys() throws IllegalAccessException {
        Set<String> keys = new TreeSet<>();
        for (ErrorCode errorCode : ErrorCode.values()) {
            keys.add(errorCode.key());
        }
        for (Field field : MessageKeys.class.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType() == String.class) {
                keys.add((String) field.get(null));
            }
        }
        return keys;
    }

    private static boolean isConfigurationProperties(JavaClass javaClass) {
        return javaClass.isAnnotatedWith(ConfigurationProperties.class)
                || javaClass.getEnclosingClass().map(DefaultTranslationsTest::isConfigurationProperties).orElse(false);
    }

    private static Stream<Annotation> annotations(Field field) {
        return Stream.concat(Arrays.stream(field.getAnnotations()), annotations(field.getAnnotatedType()));
    }

    private static Stream<Annotation> annotations(AnnotatedType type) {
        Stream<AnnotatedType> nested = type instanceof AnnotatedParameterizedType parameterized
                ? Arrays.stream(parameterized.getAnnotatedActualTypeArguments()) : Stream.empty();
        return Stream
            .concat(Arrays.stream(type.getAnnotations()), nested.flatMap(DefaultTranslationsTest::annotations));
    }

    private static Map<String, LocalizedText> translations() {
        return DefaultTranslations.load(JsonMapper.builder().build());
    }
}
