package io.github.blueprintplatform.openapi.generics.server.core.pipeline;

import static io.github.blueprintplatform.openapi.generics.server.core.schema.constant.ContainerNames.PAGE;
import static io.github.blueprintplatform.openapi.generics.server.core.schema.constant.VendorExtensions.DATA_ITEM;
import static io.github.blueprintplatform.openapi.generics.server.core.schema.constant.VendorExtensions.IGNORE_MODEL;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import io.github.blueprintplatform.openapi.generics.contract.envelope.ServiceResponse;
import io.github.blueprintplatform.openapi.generics.contract.paging.Page;
import io.github.blueprintplatform.openapi.generics.server.core.introspection.ResponseTypeDescriptor;
import io.github.blueprintplatform.openapi.generics.server.core.introspection.ResponseTypeDiscoveryStrategy;
import io.github.blueprintplatform.openapi.generics.server.core.introspection.ResponseTypeIntrospector;
import io.github.blueprintplatform.openapi.generics.server.core.introspection.container.descriptor.ContainerMatchMode;
import io.github.blueprintplatform.openapi.generics.server.core.introspection.container.descriptor.ContainerShape;
import io.github.blueprintplatform.openapi.generics.server.core.introspection.container.descriptor.ContainerSource;
import io.github.blueprintplatform.openapi.generics.server.core.introspection.container.descriptor.SupportedContainerDescriptor;
import io.github.blueprintplatform.openapi.generics.server.core.schema.ContractSchemaExclusionApplier;
import io.github.blueprintplatform.openapi.generics.server.core.schema.WrapperSchemaProcessor;
import io.github.blueprintplatform.openapi.generics.server.core.schema.enrichment.ContainerSchemaMetadataResolver;
import io.github.blueprintplatform.openapi.generics.server.core.schema.enrichment.WrapperSchemaEnricher;
import io.github.blueprintplatform.openapi.generics.server.core.schema.extraction.ArrayItemReferenceExtractor;
import io.github.blueprintplatform.openapi.generics.server.core.schema.resolution.ComponentContainerSchemaResolver;
import io.github.blueprintplatform.openapi.generics.server.core.schema.resolution.WrapperPayloadArraySchemaResolver;
import io.github.blueprintplatform.openapi.generics.server.core.validation.OpenApiContractGuard;
import io.github.blueprintplatform.openapi.generics.server.exception.OpenApiContractValidationException;
import io.github.blueprintplatform.openapi.generics.server.exception.OpenApiProjectionException;
import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.media.ArraySchema;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.core.ResolvableType;

@Tag("unit")
@DisplayName("Unit Test: OpenApiPipelineOrchestrator")
class OpenApiPipelineOrchestratorTest {

  @Test
  @DisplayName("run -> should execute full pipeline for discovered descriptors")
  void run_shouldExecuteFullPipeline() {
    ContractSchemaExclusionApplier marker = mock(ContractSchemaExclusionApplier.class);
    ResponseTypeDiscoveryStrategy discoveryStrategy = mock(ResponseTypeDiscoveryStrategy.class);
    ResponseTypeIntrospector introspector = mock(ResponseTypeIntrospector.class);
    WrapperSchemaProcessor wrapperSchemaProcessor = mock(WrapperSchemaProcessor.class);
    OpenApiContractGuard contractGuard = mock(OpenApiContractGuard.class);

    OpenApiPipelineOrchestrator orchestrator =
        new OpenApiPipelineOrchestrator(
            marker, discoveryStrategy, introspector, wrapperSchemaProcessor, contractGuard);

    OpenAPI openApi = new OpenAPI();

    ResolvableType type1 = ResolvableType.forClass(String.class);
    ResolvableType type2 = ResolvableType.forClass(Integer.class);

    ResponseTypeDescriptor descriptor1 =
        ResponseTypeDescriptor.simple(ServiceResponse.class, "data", "CustomerDto");

    ResponseTypeDescriptor descriptor2 =
        ResponseTypeDescriptor.container(
            ServiceResponse.class,
            "data",
            new SupportedContainerDescriptor(
                Page.class,
                PAGE,
                PAGE,
                ContainerShape.OBJECT_WITH_ITEM_ARRAY,
                "content",
                ContainerSource.BUILT_IN,
                ContainerMatchMode.EXACT),
            "OrderDto");

    when(discoveryStrategy.discover()).thenReturn(Set.of(type1, type2));
    when(introspector.extract(type1)).thenReturn(Optional.of(descriptor1));
    when(introspector.extract(type2)).thenReturn(Optional.of(descriptor2));

    orchestrator.run(openApi);

    verify(discoveryStrategy).discover();
    verify(introspector).extract(type1);
    verify(introspector).extract(type2);
    verify(wrapperSchemaProcessor).process(openApi, descriptor1);
    verify(wrapperSchemaProcessor).process(openApi, descriptor2);
    verify(marker).apply(openApi, Set.of(descriptor1, descriptor2));
    verify(contractGuard).validate(openApi, Set.of(descriptor1, descriptor2));
    verifyNoMoreInteractions(wrapperSchemaProcessor, marker, contractGuard);
  }

  @Test
  @DisplayName("run -> should skip unsupported response types")
  void run_shouldSkipUnsupportedResponseTypes() {
    ContractSchemaExclusionApplier marker = mock(ContractSchemaExclusionApplier.class);
    ResponseTypeDiscoveryStrategy discoveryStrategy = mock(ResponseTypeDiscoveryStrategy.class);
    ResponseTypeIntrospector introspector = mock(ResponseTypeIntrospector.class);
    WrapperSchemaProcessor wrapperSchemaProcessor = mock(WrapperSchemaProcessor.class);
    OpenApiContractGuard contractGuard = mock(OpenApiContractGuard.class);

    OpenApiPipelineOrchestrator orchestrator =
        new OpenApiPipelineOrchestrator(
            marker, discoveryStrategy, introspector, wrapperSchemaProcessor, contractGuard);

    OpenAPI openApi = new OpenAPI();

    ResolvableType supported = ResolvableType.forClass(String.class);
    ResolvableType unsupported = ResolvableType.forClass(Double.class);

    ResponseTypeDescriptor descriptor =
        ResponseTypeDescriptor.simple(ServiceResponse.class, "data", "CustomerDto");

    when(discoveryStrategy.discover()).thenReturn(Set.of(supported, unsupported));
    when(introspector.extract(supported)).thenReturn(Optional.of(descriptor));
    when(introspector.extract(unsupported)).thenReturn(Optional.empty());

    orchestrator.run(openApi);

    verify(wrapperSchemaProcessor).process(openApi, descriptor);
    verify(marker).apply(openApi, Set.of(descriptor));
    verify(contractGuard).validate(openApi, Set.of(descriptor));
    verifyNoMoreInteractions(wrapperSchemaProcessor, marker, contractGuard);
  }

  @Test
  @DisplayName("run -> should continue with empty descriptor set")
  void run_shouldContinueWithEmptyDescriptorSet() {
    ContractSchemaExclusionApplier marker = mock(ContractSchemaExclusionApplier.class);
    ResponseTypeDiscoveryStrategy discoveryStrategy = mock(ResponseTypeDiscoveryStrategy.class);
    ResponseTypeIntrospector introspector = mock(ResponseTypeIntrospector.class);
    WrapperSchemaProcessor wrapperSchemaProcessor = mock(WrapperSchemaProcessor.class);
    OpenApiContractGuard contractGuard = mock(OpenApiContractGuard.class);

    OpenApiPipelineOrchestrator orchestrator =
        new OpenApiPipelineOrchestrator(
            marker, discoveryStrategy, introspector, wrapperSchemaProcessor, contractGuard);

    OpenAPI openApi = new OpenAPI();
    ResolvableType unsupported = ResolvableType.forClass(String.class);

    when(discoveryStrategy.discover()).thenReturn(Set.of(unsupported));
    when(introspector.extract(unsupported)).thenReturn(Optional.empty());

    orchestrator.run(openApi);

    verify(discoveryStrategy).discover();
    verify(introspector).extract(unsupported);
    verifyNoInteractions(wrapperSchemaProcessor);
    verify(marker).apply(openApi, Set.of());
    verify(contractGuard).validate(openApi, Set.of());
  }

  @Test
  @DisplayName("run -> should preserve and reapply the projection on the same document")
  void run_shouldPreserveAndReapplyProjection() throws Exception {
    var descriptor =
        ResponseTypeDescriptor.container(
            ServiceResponse.class,
            "data",
            new SupportedContainerDescriptor(
                Page.class,
                PAGE,
                PAGE,
                ContainerShape.OBJECT_WITH_ITEM_ARRAY,
                "content",
                ContainerSource.BUILT_IN,
                ContainerMatchMode.EXACT),
            "CustomerDto");
    var orchestrator = realProjectionFor(descriptor);
    var wrapper =
        new ObjectSchema()
            .addProperty("data", new Schema<>().$ref("#/components/schemas/PageCustomerDto"));
    wrapper.setName("ServiceResponsePageCustomerDto");
    var page =
        new ObjectSchema()
            .addProperty(
                "content",
                new ArraySchema().items(new Schema<>().$ref("#/components/schemas/CustomerDto")));
    var openApi =
        new OpenAPI()
            .components(
                new Components()
                    .addSchemas("ServiceResponsePageCustomerDto", wrapper)
                    .addSchemas("PageCustomerDto", page)
                    .addSchemas("CustomerDto", new ObjectSchema()));

    orchestrator.run(openApi);
    assertEquals("CustomerDto", wrapper.getExtensions().get(DATA_ITEM));
    assertEquals(Boolean.TRUE, page.getExtensions().get(IGNORE_MODEL));
    var projected = Json.mapper().valueToTree(openApi);

    orchestrator.run(openApi);
    assertEquals(projected, Json.mapper().valueToTree(openApi));

    wrapper.getExtensions().remove(DATA_ITEM);
    orchestrator.run(openApi);
    assertEquals(projected, Json.mapper().valueToTree(openApi));
  }

  @Test
  @DisplayName("run -> should validate the same document again after a failed projection")
  void run_shouldValidateAgainAfterFailure() {
    var orchestrator =
        realProjectionFor(
            ResponseTypeDescriptor.simple(ServiceResponse.class, "data", "CustomerDto"));
    var wrapper = new ObjectSchema();
    var openApi =
        new OpenAPI()
            .components(new Components().addSchemas("ServiceResponseCustomerDto", wrapper));

    var first =
        assertThrows(OpenApiContractValidationException.class, () -> orchestrator.run(openApi));
    var second =
        assertThrows(OpenApiContractValidationException.class, () -> orchestrator.run(openApi));
    assertEquals(first.getMessage(), second.getMessage());

    wrapper.addProperty("data", new ObjectSchema());
    assertDoesNotThrow(() -> orchestrator.run(openApi));
  }

  @Test
  @DisplayName("run -> should process different OpenAPI instances independently")
  void run_shouldProcessDifferentOpenApiInstancesIndependently() {
    ContractSchemaExclusionApplier marker = mock(ContractSchemaExclusionApplier.class);
    ResponseTypeDiscoveryStrategy discoveryStrategy = mock(ResponseTypeDiscoveryStrategy.class);
    ResponseTypeIntrospector introspector = mock(ResponseTypeIntrospector.class);
    WrapperSchemaProcessor wrapperSchemaProcessor = mock(WrapperSchemaProcessor.class);
    OpenApiContractGuard contractGuard = mock(OpenApiContractGuard.class);

    OpenApiPipelineOrchestrator orchestrator =
        new OpenApiPipelineOrchestrator(
            marker, discoveryStrategy, introspector, wrapperSchemaProcessor, contractGuard);

    OpenAPI openApi1 = new OpenAPI();
    OpenAPI openApi2 = new OpenAPI();

    ResolvableType type = ResolvableType.forClass(String.class);
    ResponseTypeDescriptor descriptor =
        ResponseTypeDescriptor.simple(ServiceResponse.class, "data", "CustomerDto");

    when(discoveryStrategy.discover()).thenReturn(Set.of(type));
    when(introspector.extract(type)).thenReturn(Optional.of(descriptor));

    orchestrator.run(openApi1);
    orchestrator.run(openApi2);

    verify(discoveryStrategy, times(2)).discover();
    verify(introspector, times(2)).extract(type);
    verify(wrapperSchemaProcessor).process(same(openApi1), eq(descriptor));
    verify(wrapperSchemaProcessor).process(same(openApi2), eq(descriptor));
    verify(marker).apply(same(openApi1), eq(Set.of(descriptor)));
    verify(marker).apply(same(openApi2), eq(Set.of(descriptor)));
    verify(contractGuard).validate(same(openApi1), eq(Set.of(descriptor)));
    verify(contractGuard).validate(same(openApi2), eq(Set.of(descriptor)));
  }

  @Test
  @DisplayName("run -> should propagate schema processing failure")
  void run_shouldPropagateSchemaProcessingFailure() {
    ContractSchemaExclusionApplier marker = mock(ContractSchemaExclusionApplier.class);
    ResponseTypeDiscoveryStrategy discoveryStrategy = mock(ResponseTypeDiscoveryStrategy.class);
    ResponseTypeIntrospector introspector = mock(ResponseTypeIntrospector.class);
    WrapperSchemaProcessor wrapperSchemaProcessor = mock(WrapperSchemaProcessor.class);
    OpenApiContractGuard contractGuard = mock(OpenApiContractGuard.class);

    OpenApiPipelineOrchestrator orchestrator =
        new OpenApiPipelineOrchestrator(
            marker, discoveryStrategy, introspector, wrapperSchemaProcessor, contractGuard);

    OpenAPI openApi = new OpenAPI();
    ResolvableType type = ResolvableType.forClass(String.class);
    ResponseTypeDescriptor descriptor =
        ResponseTypeDescriptor.simple(ServiceResponse.class, "data", "CustomerDto");

    when(discoveryStrategy.discover()).thenReturn(Set.of(type));
    when(introspector.extract(type)).thenReturn(Optional.of(descriptor));

    OpenApiProjectionException failure = new OpenApiProjectionException("schema failure");

    doThrow(failure).when(wrapperSchemaProcessor).process(openApi, descriptor);

    OpenApiProjectionException exception =
        assertThrows(OpenApiProjectionException.class, () -> orchestrator.run(openApi));

    assertSame(failure, exception);
    assertEquals("schema failure", exception.getMessage());

    verify(wrapperSchemaProcessor).process(openApi, descriptor);
    verifyNoInteractions(marker, contractGuard);
  }

  private static OpenApiPipelineOrchestrator realProjectionFor(ResponseTypeDescriptor descriptor) {
    var type = ResolvableType.forClass(ServiceResponse.class);
    var introspector = mock(ResponseTypeIntrospector.class);
    when(introspector.extract(type)).thenReturn(Optional.of(descriptor));
    var resolver =
        new ContainerSchemaMetadataResolver(
            new WrapperPayloadArraySchemaResolver(),
            new ComponentContainerSchemaResolver(),
            new ArrayItemReferenceExtractor());
    return new OpenApiPipelineOrchestrator(
        new ContractSchemaExclusionApplier(),
        () -> Set.of(type),
        introspector,
        new WrapperSchemaProcessor(new WrapperSchemaEnricher(resolver)),
        new OpenApiContractGuard());
  }
}
