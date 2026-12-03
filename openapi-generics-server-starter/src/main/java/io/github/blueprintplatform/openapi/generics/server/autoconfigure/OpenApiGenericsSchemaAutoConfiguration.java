package io.github.blueprintplatform.openapi.generics.server.autoconfigure;

import io.github.blueprintplatform.openapi.generics.server.core.schema.WrapperSchemaProcessor;
import io.github.blueprintplatform.openapi.generics.server.core.schema.enrichment.ContainerSchemaMetadataResolver;
import io.github.blueprintplatform.openapi.generics.server.core.schema.enrichment.WrapperSchemaEnricher;
import io.github.blueprintplatform.openapi.generics.server.core.schema.extraction.ArrayItemReferenceExtractor;
import io.github.blueprintplatform.openapi.generics.server.core.schema.resolution.ComponentContainerSchemaResolver;
import io.github.blueprintplatform.openapi.generics.server.core.schema.resolution.WrapperPayloadArraySchemaResolver;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;

/**
 * Schema auto-configuration for OpenAPI Generics server support.
 *
 * <p>Registers schema resolution and enrichment components used to process projected generic
 * wrapper schemas.
 */
@AutoConfiguration(before = OpenApiGenericsAutoConfiguration.class)
@ConditionalOnClass(OpenApiCustomizer.class)
@ConditionalOnWebApplication
public class OpenApiGenericsSchemaAutoConfiguration {

  /** Creates the schema projection configuration. */
  public OpenApiGenericsSchemaAutoConfiguration() {
    // Spring creates and wires the schema collaborators through the bean factory methods.
  }

  /**
   * Provides the extractor for array item component references.
   *
   * @return the array item reference extractor
   */
  @Bean
  @ConditionalOnMissingBean(ArrayItemReferenceExtractor.class)
  public ArrayItemReferenceExtractor arrayItemReferenceExtractor() {
    return new ArrayItemReferenceExtractor();
  }

  /**
   * Provides the resolver for containers defined as components.
   *
   * @return the component container schema resolver
   */
  @Bean
  @ConditionalOnMissingBean(ComponentContainerSchemaResolver.class)
  public ComponentContainerSchemaResolver componentContainerSchemaResolver() {
    return new ComponentContainerSchemaResolver();
  }

  /**
   * Provides the resolver for array schemas defined on wrapper payload properties.
   *
   * @return the inline payload array resolver
   */
  @Bean
  @ConditionalOnMissingBean(WrapperPayloadArraySchemaResolver.class)
  public WrapperPayloadArraySchemaResolver wrapperPayloadArraySchemaResolver() {
    return new WrapperPayloadArraySchemaResolver();
  }

  /**
   * Provides the resolver for wrapper container metadata.
   *
   * @param wrapperPayloadArraySchemaResolver resolver for inline payload arrays
   * @param componentContainerSchemaResolver resolver for component-based containers
   * @param arrayItemReferenceExtractor extractor for array item component names
   * @return the container schema metadata resolver
   */
  @Bean
  @ConditionalOnMissingBean
  public ContainerSchemaMetadataResolver containerSchemaMetadataResolver(
      WrapperPayloadArraySchemaResolver wrapperPayloadArraySchemaResolver,
      ComponentContainerSchemaResolver componentContainerSchemaResolver,
      ArrayItemReferenceExtractor arrayItemReferenceExtractor) {
    return new ContainerSchemaMetadataResolver(
        wrapperPayloadArraySchemaResolver,
        componentContainerSchemaResolver,
        arrayItemReferenceExtractor);
  }

  /**
   * Provides the component that adds container extensions to wrapper schemas.
   *
   * @param containerSchemaMetadataResolver resolver for wrapper container metadata
   * @return the wrapper schema enricher
   */
  @Bean
  @ConditionalOnMissingBean
  public WrapperSchemaEnricher wrapperSchemaEnricher(
      ContainerSchemaMetadataResolver containerSchemaMetadataResolver) {
    return new WrapperSchemaEnricher(containerSchemaMetadataResolver);
  }

  /**
   * Provides the processor that applies wrapper and container metadata.
   *
   * @param enricher component that adds container extensions
   * @return the wrapper schema processor
   */
  @Bean
  @ConditionalOnMissingBean
  public WrapperSchemaProcessor wrapperSchemaProcessor(WrapperSchemaEnricher enricher) {
    return new WrapperSchemaProcessor(enricher);
  }
}
