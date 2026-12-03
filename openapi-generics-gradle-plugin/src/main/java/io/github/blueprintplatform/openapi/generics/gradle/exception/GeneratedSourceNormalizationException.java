package io.github.blueprintplatform.openapi.generics.gradle.exception;

/** Raised when generated Java sources cannot be normalized deterministically. */
// Preserve the shared Gradle exception contract and its Gradle/JDK ancestry.
@SuppressWarnings("java:S110")
public final class GeneratedSourceNormalizationException
        extends OpenApiGenericsGradleException {

    /**
     * Reports a generated-source normalization failure.
     *
     * @param message diagnostic message
     */
    public GeneratedSourceNormalizationException(String message) {
        super(message);
    }

    /**
     * Reports a generated-source normalization failure and retains its cause.
     *
     * @param message diagnostic message
     * @param cause underlying failure
     */
    public GeneratedSourceNormalizationException(
            String message,
            Throwable cause) {

        super(message, cause);
    }
}
