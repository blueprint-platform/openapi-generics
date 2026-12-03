package io.github.blueprintplatform.openapi.generics.gradle.integration;

import io.github.blueprintplatform.openapi.generics.gradle.dependency.OpenApiGenericsFormattingClasspath;
import io.github.blueprintplatform.openapi.generics.gradle.generation.OpenApiGenericsGeneratedSourceRegistrar;
import io.github.blueprintplatform.openapi.generics.gradle.generation.OpenApiGenericsGenerateTaskConfigurer;
import io.github.blueprintplatform.openapi.generics.gradle.template.OpenApiGenericsTemplateLifecycle;
import io.github.blueprintplatform.openapi.generics.gradle.template.OpenApiGenericsTemplateRuntime;
import org.gradle.api.Project;
import org.gradle.api.artifacts.Configuration;
import org.openapitools.generator.gradle.plugin.tasks.GenerateTask;

/**
 * Installs OpenAPI Generics behavior after the official OpenAPI Generator Gradle plugin is present.
 */
public final class OpenApiGeneratorIntegration {

    private final OpenApiGeneratorCompatibility compatibility;
    private final OpenApiGenericsTemplateLifecycle templateLifecycle;
    private final OpenApiGenericsFormattingClasspath formattingClasspath;
    private final OpenApiGenericsGeneratedSourceRegistrar generatedSourceRegistrar;
    private final OpenApiGenericsGenerateTaskConfigurer taskConfigurer;

    /**
     * Creates the integration for the official generator plugin.
     *
     * @param compatibility checker for the extra generator configuration
     * @param templateLifecycle template preparation and codegen registration
     * @param formattingClasspath formatter dependency registration
     * @param generatedSourceRegistrar Java source registration for selected tasks
     * @param taskConfigurer configuration for selected generation tasks
     */
    public OpenApiGeneratorIntegration(
            OpenApiGeneratorCompatibility compatibility,
            OpenApiGenericsTemplateLifecycle templateLifecycle,
            OpenApiGenericsFormattingClasspath formattingClasspath,
            OpenApiGenericsGeneratedSourceRegistrar generatedSourceRegistrar,
            OpenApiGenericsGenerateTaskConfigurer taskConfigurer) {

        this.compatibility = compatibility;
        this.templateLifecycle = templateLifecycle;
        this.formattingClasspath = formattingClasspath;
        this.generatedSourceRegistrar = generatedSourceRegistrar;
        this.taskConfigurer = taskConfigurer;
    }

    /**
     * Wires template preparation, Java source registration, and generation task hooks.
     *
     * @param project project receiving the integration
     */
    public void install(Project project) {
        Configuration generatorRuntimeClasspath =
                compatibility.requireGeneratorExtraConfiguration(project);

        OpenApiGenericsTemplateRuntime templateRuntime =
                templateLifecycle.register(
                        project,
                        generatorRuntimeClasspath);

        Configuration formatterRuntimeClasspath =
                formattingClasspath.register(project);

        /*
         * Project-level Java compilation wiring must be installed before entering
         * GenerateTask.configureEach callbacks. Gradle 9.x mutation guards reject configuring
         * another task provider from inside a task-container configuration callback.
         */
        generatedSourceRegistrar.install(project);

        project.getTasks()
                .withType(GenerateTask.class)
                .configureEach(
                        task ->
                                taskConfigurer.configure(
                                        project,
                                        task,
                                        templateRuntime,
                                        generatorRuntimeClasspath,
                                        formatterRuntimeClasspath));

        /*
         * Apply template ownership after consumer task configuration. Replacing templateDir
         * with an absent provider would erase the official extension binding on ordinary
         * tasks; resolving selection inside the earlier configureEach callback is premature.
         */
        project.afterEvaluate(
                ignored -> project.getTasks()
                        .withType(GenerateTask.class)
                        .configureEach(task -> taskConfigurer.configureTemplate(task, templateRuntime)));

        project.getLogger()
                .info(
                        "OpenAPI Generics integration installed with template task '{}' "
                                + "and embedded formatter configuration '{}'.",
                        templateRuntime.preparationTask().getName(),
                        OpenApiGenericsFormattingClasspath.CONFIGURATION_NAME);
    }
}
