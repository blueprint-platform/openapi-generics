package io.github.blueprintplatform.openapi.generics.gradle.template;

/**
 * Shared paths used by the effective-template preparation pipeline.
 */
public final class OpenApiGenericsTemplateLayout {

    /** Name of the task that prepares the effective templates. */
    public static final String PREPARE_TASK_NAME =
            "prepareOpenApiGenericsTemplates";

    /** Gradle task group for template preparation. */
    public static final String TASK_GROUP =
            "OpenAPI Generics";

    /** Build-directory path of the prepared templates. */
    public static final String EFFECTIVE_TEMPLATE_DIRECTORY =
            "openapi-generics/templates/effective";

    /** Location of the upstream model template in the official generator artifact. */
    public static final String UPSTREAM_MODEL_TEMPLATE =
            "Java/model.mustache";

    /** Classpath root of the project overlays in the codegen artifact. */
    public static final String OVERLAY_ROOT =
            "META-INF/openapi-generics/templates/";

    private OpenApiGenericsTemplateLayout() {
    }
}
