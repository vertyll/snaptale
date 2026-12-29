package com.vertyll.snaptale.openapi;

import java.util.Arrays;
import java.util.Iterator;

import org.jspecify.annotations.Nullable;

import com.vertyll.snaptale.common.Identifier;

import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverter;
import io.swagger.v3.core.converter.ModelConverterContext;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;

/** Describes an {@link Identifier} as the string it is in JSON, whatever the database keeps. */
final class IdentifiersAsStrings implements ModelConverter {

    @Override
    public @Nullable Schema<?> resolve(
        AnnotatedType type,
        ModelConverterContext context,
        Iterator<ModelConverter> chain
    ) {
        if (isIdentifier(type)) {
            return new StringSchema();
        }
        return chain.hasNext() ? chain.next().resolve(type, context, chain) : null;
    }

    private static boolean isIdentifier(AnnotatedType type) {
        return type.getCtxAnnotations() != null
                && Arrays.stream(type.getCtxAnnotations()).anyMatch(Identifier.class::isInstance);
    }
}
