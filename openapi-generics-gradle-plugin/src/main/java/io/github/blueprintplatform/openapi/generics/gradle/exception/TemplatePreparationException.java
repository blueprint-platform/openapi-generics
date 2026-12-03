package io.github.blueprintplatform.openapi.generics.gradle.exception;

/**
 * Raised when effective OpenAPI Generics templates cannot be prepared deterministically.
 */
// Preserve the shared Gradle exception contract and its Gradle/JDK ancestry.
@SuppressWarnings("java:S110")
public final class TemplatePreparationException
        extends OpenApiGenericsGradleException {

    /**
     * Reports a template preparation failure.
     *
     * @param message diagnostic message
     */
    public TemplatePreparationException(String message) {
        super(message);
    }

    /**
     * Reports a template preparation failure and retains its cause.
     *
     * @param message diagnostic message
     * @param cause underlying failure
     */
    public TemplatePreparationException(
            String message,
            Throwable cause) {

        super(message, cause);
    }
}
