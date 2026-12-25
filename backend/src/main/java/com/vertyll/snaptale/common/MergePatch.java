package com.vertyll.snaptale.common;

import org.springframework.stereotype.Component;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindException;
import org.springframework.validation.Validator;

import lombok.RequiredArgsConstructor;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * Applies a JSON Merge Patch (RFC 7396): the fields it names are set, {@code null} clears one, and what it leaves out
 * stays as it was.
 */
@Component
@RequiredArgsConstructor
public class MergePatch {

    public static final String MEDIA_TYPE = "application/merge-patch+json";

    private final ObjectMapper mapper;
    private final Validator validator;

    /**
     * Changes the fields of a request, as it would describe the resource now, and checks the result as a whole.
     *
     * @throws BindException
     *     when the changed fields break a constraint
     */
    public <T> T apply(T current, ObjectNode patch, Class<T> type) throws BindException {
        ObjectNode merged = mapper.valueToTree(current);
        merge(merged, patch);
        T changed = read(merged, type);
        BeanPropertyBindingResult result = new BeanPropertyBindingResult(changed, "patch");
        validator.validate(changed, result);
        if (result.hasErrors()) {
            throw new BindException(result);
        }
        return changed;
    }

    /** A field the request does not have, or one of another type, is the client's mistake. */
    private <T> T read(ObjectNode merged, Class<T> type) {
        try {
            return mapper.treeToValue(merged, type);
        } catch (JacksonException _) {
            throw new InvalidRequestException(MessageKeys.INVALID_FORM);
        }
    }

    /** A cleared field stays as a {@code null}, which the request says whether it takes. */
    private static void merge(ObjectNode target, ObjectNode patch) {
        patch.forEachEntry((name, value) -> {
            JsonNode present = target.get(name);
            if (value instanceof ObjectNode nested && present instanceof ObjectNode inner) {
                merge(inner, nested);
            } else {
                target.set(name, value);
            }
        });
    }
}
