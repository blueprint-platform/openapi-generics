package io.github.blueprintplatform.openapi.generics.gradle.formatting;

import org.gradle.api.file.ConfigurableFileCollection;

/**
 * Managed task-local inputs used by generated-source normalization.
 *
 * <p>Gradle instantiates this extension through its implicit public no-argument constructor.
 */
public abstract class OpenApiGenericsFormattingSpec {

    /** Extension name used to attach formatting inputs to a generation task. */
    public static final String EXTENSION_NAME = "openApiGenericsFormatting";

    /** {@return the formatter classpath captured for execution} */
    public abstract ConfigurableFileCollection getFormatterClasspath();

    /** {@return the file collection holding the effective generated Java directory} */
    public abstract ConfigurableFileCollection getGeneratedJavaDirectory();
}
