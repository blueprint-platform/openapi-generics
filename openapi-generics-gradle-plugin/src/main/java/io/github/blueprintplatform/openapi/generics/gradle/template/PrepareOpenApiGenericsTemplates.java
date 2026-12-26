package io.github.blueprintplatform.openapi.generics.gradle.template;

import io.github.blueprintplatform.openapi.generics.gradle.template.io.OpenApiGenericsTemplatePreparer;
import org.gradle.api.DefaultTask;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.tasks.CacheableTask;
import org.gradle.api.tasks.Classpath;
import org.gradle.api.tasks.OutputDirectory;
import org.gradle.api.tasks.TaskAction;

import java.io.File;
import java.nio.file.Path;
import java.util.List;

/**
 * Produces the effective Java template directory used by OpenAPI Generics generation tasks.
 *
 * <p>The task declares Gradle inputs and outputs and delegates template preparation to the
 * framework-independent preparation pipeline.
 */
@CacheableTask
public abstract class PrepareOpenApiGenericsTemplates extends DefaultTask {

    /**
     * Creates the Gradle task that prepares the effective Java templates.
     *
     * <p>Retains the public constructor exposed by earlier releases for reflective lookup.
     */
    @SuppressWarnings("java:S5993")
    public PrepareOpenApiGenericsTemplates() {}

    /** {@return the official generator artifacts searched for the upstream template} */
    @Classpath
    public abstract ConfigurableFileCollection getOpenApiGeneratorArtifacts();

    /** {@return the platform codegen artifacts searched for template overlays} */
    @Classpath
    public abstract ConfigurableFileCollection getOpenApiGenericsCodegenArtifacts();

    /** {@return the directory for the prepared templates} */
    @OutputDirectory
    public abstract DirectoryProperty getOutputDirectory();

    /** Builds the effective template directory from the task's resolved artifacts. */
    @TaskAction
    public void prepareTemplates() {
        List<Path> generatorArtifacts =
                getOpenApiGeneratorArtifacts()
                        .getFiles()
                        .stream()
                        .map(File::toPath)
                        .toList();

        List<Path> codegenArtifacts =
                getOpenApiGenericsCodegenArtifacts()
                        .getFiles()
                        .stream()
                        .map(File::toPath)
                        .toList();

        Path outputDirectory =
                getOutputDirectory()
                        .get()
                        .getAsFile()
                        .toPath();

        new OpenApiGenericsTemplatePreparer()
                .prepare(
                        generatorArtifacts,
                        codegenArtifacts,
                        outputDirectory);
    }
}