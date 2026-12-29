package com.vertyll.snaptale.openapi;

import java.util.ArrayList;
import java.util.Iterator;

import org.jspecify.annotations.Nullable;

import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverter;
import io.swagger.v3.core.converter.ModelConverterContext;
import io.swagger.v3.oas.models.media.Schema;

/**
 * Lists the values of an enumeration, any of which may grow, as {@code examples}, and says so in the words of the
 * Zalando
 * guidelines: {@code enum} would promise a client that the list is closed.
 */
final class OpenEnumerations implements ModelConverter {

    private static final String MAY_GROW = "Extensible enum.";

    @Override
    public @Nullable Schema<?> resolve(
        AnnotatedType type,
        ModelConverterContext context,
        Iterator<ModelConverter> chain
    ) {
        Schema<?> schema = chain.hasNext() ? chain.next().resolve(type, context, chain) : null;
        if (schema != null && schema.getEnum() != null) {
            openUp(schema);
        }
        return schema;
    }

    private static <T> void openUp(Schema<T> schema) {
        String description = schema.getDescription();
        schema.setExamples(new ArrayList<>(schema.getEnum()));
        schema.setEnum(null);
        schema.setDescription(description == null ? MAY_GROW : MAY_GROW + " " + description);
    }
}
