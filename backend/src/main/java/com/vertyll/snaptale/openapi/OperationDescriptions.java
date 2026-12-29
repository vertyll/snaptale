package com.vertyll.snaptale.openapi;

import java.util.Map;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.http.HttpMethod;

import com.vertyll.snaptale.security.EndpointPermissions;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.headers.Header;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;

/**
 * Says of every endpoint what the rules of access already tell: which role it asks for, and that it refuses with a
 * problem document. A refusal anyone expects, such as {@code 401} or {@code 404}, is the {@code default} response; one
 * of the endpoint's own is an {@code @ApiResponse} on its method.
 */
final class OperationDescriptions implements OpenApiCustomizer {

    static final String BEARER = "bearerAuth";

    private static final String PROBLEM = "Problem";
    private static final String LANGUAGE = "language";
    private static final String LANGUAGE_TAG = "bcp47";
    private static final String URI_REFERENCE = "uri-reference";

    @Override
    public void customise(OpenAPI description) {
        description.schema(
            PROBLEM,
            new ObjectSchema().description("A problem document of RFC 9457; what else it carries depends on its code.")
                .addProperty("type", new StringSchema().format(URI_REFERENCE))
                .addProperty("title", new StringSchema())
                .addProperty("status", new IntegerSchema())
                .addProperty("detail", new StringSchema())
                .addProperty("instance", new StringSchema().format(URI_REFERENCE))
                .addProperty("code", new StringSchema().description("The key of the message to show."))
        );
        description.getComponents()
            .addHeaders(
                "Location",
                new Header().description("The address of what was created, relative to the request.")
                    .schema(new StringSchema().format(URI_REFERENCE))
            );
        description.getPaths()
            .forEach(
                (path, item) -> item.readOperationsMap()
                    .forEach((method, operation) -> describe(operation, HttpMethod.valueOf(method.name()), path))
            );
        sayWhichFieldsAreLanguageTags(description);
    }

    private static void describe(Operation operation, HttpMethod method, String path) {
        operation.setSecurity(
            EndpointPermissions.of(method, path)
                .stream()
                .map(permission -> new SecurityRequirement().addList(BEARER, permission))
                .toList()
        );
        Map<String, ApiResponse> responses = operation.getResponses();
        responses.forEach((status, response) -> {
            if (status.startsWith("4") || status.startsWith("5")) {
                describeProblem(response);
            }
        });
        responses.put(ApiResponses.DEFAULT, describeProblem(new ApiResponse().description("The request was refused.")));
    }

    private static void sayWhichFieldsAreLanguageTags(OpenAPI description) {
        for (Schema<?> schema : description.getComponents().getSchemas().values()) {
            if (schema.getProperties() != null && schema.getProperties().get(LANGUAGE) != null) {
                schema.getProperties().get(LANGUAGE).setFormat(LANGUAGE_TAG);
            }
        }
        description.getPaths()
            .values()
            .stream()
            .flatMap(path -> path.readOperations().stream())
            .filter(operation -> operation.getParameters() != null)
            .flatMap(operation -> operation.getParameters().stream())
            .filter(parameter -> LANGUAGE.equals(parameter.getName()))
            .forEach(parameter -> parameter.getSchema().setFormat(LANGUAGE_TAG));
    }

    private static ApiResponse describeProblem(ApiResponse response) {
        return response.content(
            new Content().addMediaType(
                "application/problem+json",
                new MediaType().schema(new Schema<>().$ref("#/components/schemas/" + PROBLEM))
            )
        );
    }
}
