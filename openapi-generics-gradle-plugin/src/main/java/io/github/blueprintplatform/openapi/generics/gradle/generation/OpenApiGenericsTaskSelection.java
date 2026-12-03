package io.github.blueprintplatform.openapi.generics.gradle.generation;

import org.gradle.api.provider.Provider;
import org.openapitools.generator.gradle.plugin.tasks.GenerateTask;

/**
 * Represents the lazy OpenAPI Generics selection state of an official generation task.
 */
public final class OpenApiGenericsTaskSelection {

    /** Generator name that selects contract-aware generation. */
    public static final String OPENAPI_GENERICS_GENERATOR_NAME =
            "java-generics-contract";

    private static final String MISSING_GENERATOR_NAME =
            "<not configured>";

    private final String taskPath;
    private final Provider<String> generatorName;
    private final Provider<Boolean> selected;

    private OpenApiGenericsTaskSelection(
            String taskPath,
            Provider<String> generatorName) {

        this.taskPath = taskPath;
        this.generatorName = generatorName;
        this.selected =
                generatorName
                        .map(
                                OPENAPI_GENERICS_GENERATOR_NAME::equals)
                        .orElse(false);
    }

    /**
     * Captures a task's generator selection without resolving its name.
     *
     * @param task official generation task
     * @return the lazy selection state
     */
    public static OpenApiGenericsTaskSelection from(
            GenerateTask task) {

        return new OpenApiGenericsTaskSelection(
                task.getPath(),
                task.getGeneratorName());
    }

    /** {@return the Gradle path of the generation task} */
    public String getTaskPath() {
        return taskPath;
    }

    /** {@return a provider that is true when the task selects contract-aware generation} */
    public Provider<Boolean> isSelected() {
        return selected;
    }

    /** {@return the configured generator name provider, which may have no value} */
    public Provider<String> getGeneratorName() {
        return generatorName;
    }

    /** {@return the configured generator name or a placeholder for diagnostics} */
    public String getDisplayGeneratorName() {
        return generatorName.getOrElse(
                MISSING_GENERATOR_NAME);
    }
}
