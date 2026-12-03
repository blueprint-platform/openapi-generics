package io.github.blueprintplatform.openapi.generics.server.autoconfigure;

import io.github.blueprintplatform.openapi.generics.server.autoconfigure.properties.OpenApiGenericsProperties;
import io.github.blueprintplatform.openapi.generics.server.core.introspection.*;
import io.github.blueprintplatform.openapi.generics.server.core.introspection.container.resolver.ConfiguredContainerTypesResolver;
import io.github.blueprintplatform.openapi.generics.server.core.introspection.container.resolver.DefaultSupportedContainerTypesResolver;
import io.github.blueprintplatform.openapi.generics.server.core.introspection.container.resolver.SupportedContainerTypesResolver;
import io.github.blueprintplatform.openapi.generics.server.core.pipeline.OpenApiPipelineOrchestrator;
import io.github.blueprintplatform.openapi.generics.server.core.schema.ContractSchemaExclusionApplier;
import io.github.blueprintplatform.openapi.generics.server.core.schema.WrapperSchemaProcessor;
import io.github.blueprintplatform.openapi.generics.server.core.validation.OpenApiContractGuard;
import io.github.blueprintplatform.openapi.generics.server.mvc.MvcResponseTypeDiscoveryStrategy;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/**
 * Main auto-configuration for OpenAPI Generics server support.
 *
 * <p>Registers response type discovery, generic response introspection, contract guarding, and the
 * OpenAPI customization pipeline.
 */
@AutoConfiguration(after = OpenApiGenericsSchemaAutoConfiguration.class)
@ConditionalOnClass(OpenApiCustomizer.class)
@ConditionalOnWebApplication
@EnableConfigurationProperties(OpenApiGenericsProperties.class)
public class OpenApiGenericsAutoConfiguration {

  /** Creates the Spring MVC projection configuration. */
  public OpenApiGenericsAutoConfiguration() {
    // Spring supplies projection dependencies through the bean factory methods.
  }

  /**
   * Provides the MVC response discovery strategy.
   *
   * @param beanFactory bean factory used to locate MVC handler mappings
   * @return the response discovery strategy
   */
  @Bean
  @ConditionalOnClass(RequestMappingHandlerMapping.class)
  @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
  @ConditionalOnMissingBean(ResponseTypeDiscoveryStrategy.class)
  public ResponseTypeDiscoveryStrategy mvcStrategy(ListableBeanFactory beanFactory) {
    return new MvcResponseTypeDiscoveryStrategy(beanFactory);
  }

  /**
   * Provides the resolver for built-in containers.
   *
   * @return the built-in container resolver
   */
  @Bean
  @ConditionalOnMissingBean
  public SupportedContainerTypesResolver supportedContainerTypesResolver() {
    return new DefaultSupportedContainerTypesResolver();
  }

  /**
   * Provides the resolver for application container declarations.
   *
   * @return the configured container resolver
   */
  @Bean
  @ConditionalOnMissingBean
  public ConfiguredContainerTypesResolver configuredContainerTypesResolver() {
    return new ConfiguredContainerTypesResolver();
  }

  /**
   * Provides the resolver that builds the introspection policy.
   *
   * @param supportedContainerTypesResolver source of built-in container descriptors
   * @param configuredContainerTypesResolver resolver for application container declarations
   * @return the policy resolver
   */
  @Bean
  @ConditionalOnMissingBean
  public ResponseIntrospectionPolicyResolver responseIntrospectionPolicyResolver(
      SupportedContainerTypesResolver supportedContainerTypesResolver,
      ConfiguredContainerTypesResolver configuredContainerTypesResolver) {
    return new ResponseIntrospectionPolicyResolver(
        supportedContainerTypesResolver, configuredContainerTypesResolver);
  }

  /**
   * Builds the introspection policy from application properties.
   *
   * @param properties envelope and container configuration
   * @param resolver policy resolver
   * @return the resolved introspection policy
   */
  @Bean
  @ConditionalOnMissingBean
  public ResponseIntrospectionPolicy responseIntrospectionPolicy(
      OpenApiGenericsProperties properties, ResponseIntrospectionPolicyResolver resolver) {
    return resolver.resolve(properties);
  }

  /**
   * Provides an introspector configured for the supported response shapes.
   *
   * @param policy envelope and container matching policy
   * @return the response type introspector
   */
  @Bean
  @ConditionalOnMissingBean
  public ResponseTypeIntrospector responseTypeIntrospector(ResponseIntrospectionPolicy policy) {
    return new ResponseTypeIntrospector(policy);
  }

  /**
   * Provides the marker for shared schemas excluded from client generation.
   *
   * @return the schema exclusion applier
   */
  @Bean
  @ConditionalOnMissingBean
  public ContractSchemaExclusionApplier schemaGenerationControlMarker() {
    return new ContractSchemaExclusionApplier();
  }

  /**
   * Provides the validator for projected wrapper contracts.
   *
   * @return the contract guard
   */
  @Bean
  @ConditionalOnMissingBean
  public OpenApiContractGuard openApiContractGuard() {
    return new OpenApiContractGuard();
  }

  /**
   * Assembles the OpenAPI projection pipeline.
   *
   * @param contractSchemaExclusionApplier marker for shared schemas excluded from generation
   * @param discoveryStrategy source of MVC response types
   * @param introspector extractor for supported response shapes
   * @param wrapperSchemaProcessor processor that writes wrapper extensions
   * @param contractGuard validator for the projected contract
   * @return the pipeline orchestrator
   */
  @Bean
  @ConditionalOnMissingBean
  public OpenApiPipelineOrchestrator openApiPipelineOrchestrator(
      ContractSchemaExclusionApplier contractSchemaExclusionApplier,
      ResponseTypeDiscoveryStrategy discoveryStrategy,
      ResponseTypeIntrospector introspector,
      WrapperSchemaProcessor wrapperSchemaProcessor,
      OpenApiContractGuard contractGuard) {

    return new OpenApiPipelineOrchestrator(
        contractSchemaExclusionApplier,
        discoveryStrategy,
        introspector,
        wrapperSchemaProcessor,
        contractGuard);
  }

  /**
   * Exposes the projection pipeline to Springdoc.
   *
   * @param orchestrator pipeline invoked for the OpenAPI document
   * @return the Springdoc customizer
   */
  @Bean
  @ConditionalOnMissingBean(name = "openApiGenericsCustomizer")
  public OpenApiCustomizer openApiGenericsCustomizer(OpenApiPipelineOrchestrator orchestrator) {
    return orchestrator::run;
  }
}
