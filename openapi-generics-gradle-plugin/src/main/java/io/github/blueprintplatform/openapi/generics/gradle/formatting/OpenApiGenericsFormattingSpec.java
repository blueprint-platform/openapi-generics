package io.github.blueprintplatform.openapi.generics.gradle.formatting;

import org.gradle.api.file.ConfigurableFileCollection;

/** Managed task-local inputs used by generated-source normalization. */
public abstract class OpenApiGenericsFormattingSpec {

    /** Extension name used to attach formatting inputs to a generation task. */
    public static final String EXTENSION_NAME = "openApiGenericsFormatting";

    /**
     * Creates the managed formatting extension for a generation task.
     *
     * <p>Retains the public constructor exposed by earlier releases for reflective lookup.
     */
    @SuppressWarnings("java:S5993")
    public OpenApiGenericsFormattingSpec() {}

    /** {@return the formatter classpath captured for execution} */
    public abstract ConfigurableFileCollection getFormatterClasspath();

    /** {@return the file collection holding the effective generated Java directory} */
    public abstract ConfigurableFileCollection getGeneratedJavaDirectory();
}
