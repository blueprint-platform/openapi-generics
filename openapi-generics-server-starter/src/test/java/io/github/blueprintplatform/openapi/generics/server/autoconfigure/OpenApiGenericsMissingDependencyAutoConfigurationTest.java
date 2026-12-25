package io.github.blueprintplatform.openapi.generics.server.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Configuration;

@Tag("unit")
@ExtendWith(OutputCaptureExtension.class)
@DisplayName("Unit Test: OpenApiGenericsMissingDependencyAutoConfiguration")
class OpenApiGenericsMissingDependencyAutoConfigurationTest {

  private static final String WARNING = "Springdoc OpenAPI is not detected on the classpath.";

  private final WebApplicationContextRunner contextRunner =
      new WebApplicationContextRunner().withUserConfiguration(BootApplication.class);

  @Test
  @DisplayName("should start and warn once when Springdoc is missing")
  void shouldStartAndWarnOnceWhenSpringdocMissing(CapturedOutput output) {
    contextRunner
        .withClassLoader(new FilteredClassLoader(OpenApiCustomizer.class))
        .run(
            context -> {
              assertThat(context)
                  .hasNotFailed()
                  .hasSingleBean(OpenApiGenericsMissingDependencyAutoConfiguration.class);
              assertThat(output.getAll()).containsOnlyOnce(WARNING);
            });
  }

  @Test
  @DisplayName("should not warn when Springdoc is present")
  void shouldNotWarnWhenSpringdocPresent(CapturedOutput output) {
    contextRunner.run(
        context -> {
          assertThat(context)
              .hasNotFailed()
              .doesNotHaveBean(OpenApiGenericsMissingDependencyAutoConfiguration.class);
          assertThat(output.getAll()).doesNotContain(WARNING);
        });
  }

  @Configuration(proxyBeanMethods = false)
  @EnableAutoConfiguration
  static class BootApplication {}
}
