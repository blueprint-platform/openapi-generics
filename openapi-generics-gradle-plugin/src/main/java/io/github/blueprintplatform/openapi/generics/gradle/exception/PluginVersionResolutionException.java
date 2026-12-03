package io.github.blueprintplatform.openapi.generics.gradle.exception;

/**
 * Raised when an implementation version cannot be read from an artifact manifest.
 */
// Preserve the shared Gradle exception contract and its Gradle/JDK ancestry.
@SuppressWarnings("java:S110")
public final class PluginVersionResolutionException
        extends OpenApiGenericsGradleException {

    /**
     * Reports missing version metadata for a plugin component.
     *
     * @param component component name used in the diagnostic
     * @param implementationType class inspected for implementation version metadata
     */
    public PluginVersionResolutionException(
            String component,
            Class<?> implementationType) {

        super(
                "Could not determine "
                        + component
                        + " version from the artifact manifest for implementation class '"
                        + implementationType.getName()
                        + "'.");
    }
}
