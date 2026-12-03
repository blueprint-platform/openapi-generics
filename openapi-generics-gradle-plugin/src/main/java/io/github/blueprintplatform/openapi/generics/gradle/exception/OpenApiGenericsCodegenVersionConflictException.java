package io.github.blueprintplatform.openapi.generics.gradle.exception;

/**
 * Raised when the consumer declares an OpenAPI Generics codegen version that does not match
 * the applied OpenAPI Generics Gradle Plugin version.
 */
// Preserve the shared Gradle exception contract and its Gradle/JDK ancestry.
@SuppressWarnings("java:S110")
public final class OpenApiGenericsCodegenVersionConflictException
        extends OpenApiGenericsGradleException {

    /**
     * Reports a direct codegen declaration that conflicts with the platform version.
     *
     * @param expectedVersion version required by the platform plugin
     * @param declaredVersion version declared by the consumer
     * @param configurationName configuration containing the declaration
     */
    public OpenApiGenericsCodegenVersionConflictException(
            String expectedVersion,
            String declaredVersion,
            String configurationName) {

        super(
                "OpenAPI Generics codegen dependency version conflict: expected "
                        + "'io.github.blueprint-platform:openapi-generics-java-codegen:"
                        + expectedVersion
                        + "' but the consumer declared version '"
                        + declaredVersion
                        + "' in configuration '"
                        + configurationName
                        + "'. Remove the explicit dependency and let the plugin provision "
                        + "the matching codegen artifact.");
    }
}
