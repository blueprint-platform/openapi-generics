package io.github.blueprintplatform.openapi.generics.gradle.template.io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

/**
 * Manages the deterministic output directory produced by template preparation.
 */
public final class TemplateOutputDirectory {

    /** Creates a manager for prepared template output files. */
    public TemplateOutputDirectory() {
        // Filesystem changes require an explicit operation on a supplied output path.
    }

    /**
     * Removes any existing output tree and creates an empty directory.
     *
     * @param directory template output directory
     * @throws IOException if the directory cannot be reset
     */
    public void recreate(Path directory)
            throws IOException {

        if (Files.exists(directory)) {
            deleteRecursively(
                    directory);
        }

        Files.createDirectories(
                directory);
    }

    /**
     * Writes UTF-8 template text, creating missing parent directories.
     *
     * @param destination template file to write
     * @param content template text
     * @throws IOException if the file cannot be written
     */
    public void writeText(
            Path destination,
            String content)
            throws IOException {

        Files.createDirectories(
                destination.getParent());

        Files.writeString(
                destination,
                content,
                StandardCharsets.UTF_8);
    }

    private void deleteRecursively(Path root)
            throws IOException {

        try (var paths = Files.walk(root)) {
            List<Path> orderedPaths =
                    paths.sorted(
                                    Comparator.reverseOrder())
                            .toList();

            for (Path path : orderedPaths) {
                Files.delete(path);
            }
        }
    }
}