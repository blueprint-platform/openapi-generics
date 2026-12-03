package io.github.blueprintplatform.openapi.generics.server.core.pipeline;

import io.github.blueprintplatform.openapi.generics.server.core.introspection.ResponseTypeDescriptor;
import io.github.blueprintplatform.openapi.generics.server.core.introspection.ResponseTypeDiscoveryStrategy;
import io.github.blueprintplatform.openapi.generics.server.core.introspection.ResponseTypeIntrospector;
import io.github.blueprintplatform.openapi.generics.server.core.schema.ContractSchemaExclusionApplier;
import io.github.blueprintplatform.openapi.generics.server.core.schema.WrapperSchemaProcessor;
import io.github.blueprintplatform.openapi.generics.server.core.validation.OpenApiContractGuard;
import io.swagger.v3.oas.models.OpenAPI;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Orchestrates the OpenAPI projection pipeline for generic response contracts.
 *
 * <p>Coordinates response type discovery, generic type introspection, wrapper schema processing,
 * contract schema exclusion, and final OpenAPI validation.
 *
 * <p>The pipeline is executed once per OpenAPI instance.
 */
public class OpenApiPipelineOrchestrator {

  private static final Logger log = LoggerFactory.getLogger(OpenApiPipelineOrchestrator.class);

  private final Set<OpenAPI> processed = Collections.newSetFromMap(new IdentityHashMap<>());

  private final ContractSchemaExclusionApplier contractSchemaExclusionApplier;
  private final ResponseTypeDiscoveryStrategy discoveryStrategy;
  private final ResponseTypeIntrospector introspector;
  private final WrapperSchemaProcessor wrapperSchemaProcessor;
  private final OpenApiContractGuard contractGuard;

  /**
   * Creates the projection pipeline with its discovery, enrichment, and validation stages.
   *
   * @param contractSchemaExclusionApplier marker for shared schemas excluded from generation
   * @param discoveryStrategy source of MVC response types
   * @param introspector extractor for supported response shapes
   * @param wrapperSchemaProcessor processor that writes wrapper extensions
   * @param contractGuard validator for the projected contract
   */
  public OpenApiPipelineOrchestrator(
      ContractSchemaExclusionApplier contractSchemaExclusionApplier,
      ResponseTypeDiscoveryStrategy discoveryStrategy,
      ResponseTypeIntrospector introspector,
      WrapperSchemaProcessor wrapperSchemaProcessor,
      OpenApiContractGuard contractGuard) {

    this.contractSchemaExclusionApplier = contractSchemaExclusionApplier;
    this.discoveryStrategy = discoveryStrategy;
    this.introspector = introspector;
    this.wrapperSchemaProcessor = wrapperSchemaProcessor;
    this.contractGuard = contractGuard;
  }

  /**
   * Discovers response types, enriches their schemas, and validates each document once.
   *
   * @param openApi OpenAPI document to process in place
   */
  public void run(OpenAPI openApi) {
    if (!processed.add(openApi)) {
      log.debug("Pipeline already executed → skipping");
      return;
    }

    log.debug("OpenAPI pipeline started");

    Set<ResponseTypeDescriptor> descriptors = discoverDescriptors();
    log.debug("Discovered {} contract-aware response types", descriptors.size());

    descriptors.forEach(descriptor -> wrapperSchemaProcessor.process(openApi, descriptor));
    log.debug("Processed {} wrapper schemas", descriptors.size());

    contractSchemaExclusionApplier.apply(openApi, descriptors);
    log.debug("Applied ignore markers to managed schemas");

    contractGuard.validate(openApi, descriptors);

    log.debug("OpenAPI pipeline completed successfully");
  }

  private Set<ResponseTypeDescriptor> discoverDescriptors() {
    Set<ResponseTypeDescriptor> discovered = new LinkedHashSet<>();

    discoveryStrategy
        .discover()
        .forEach(type -> introspector.extract(type).ifPresent(discovered::add));

    return discovered;
  }
}
