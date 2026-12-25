package io.github.blueprintplatform.openapi.generics.server.core.validation;

import static io.github.blueprintplatform.openapi.generics.server.core.schema.constant.ContainerNames.PAGE;
import static io.github.blueprintplatform.openapi.generics.server.core.schema.constant.VendorExtensions.*;
import static org.junit.jupiter.api.Assertions.*;

import io.github.blueprintplatform.openapi.generics.contract.envelope.ServiceResponse;
import io.github.blueprintplatform.openapi.generics.contract.paging.Page;
import io.github.blueprintplatform.openapi.generics.server.core.introspection.ResponseTypeDescriptor;
import io.github.blueprintplatform.openapi.generics.server.core.introspection.container.descriptor.ContainerMatchMode;
import io.github.blueprintplatform.openapi.generics.server.core.introspection.container.descriptor.ContainerShape;
import io.github.blueprintplatform.openapi.generics.server.core.introspection.container.descriptor.ContainerSource;
import io.github.blueprintplatform.openapi.generics.server.core.introspection.container.descriptor.SupportedContainerDescriptor;
import io.github.blueprintplatform.openapi.generics.server.exception.OpenApiContractValidationException;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.media.ComposedSchema;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@Tag("unit")
@DisplayName("Unit Test: OpenApiContractGuard")
class OpenApiContractGuardTest {

  private final OpenApiContractGuard guard = new OpenApiContractGuard();

  @Test
  @DisplayName("validate -> should pass for valid simple wrapper")
  void validate_shouldPass_forValidSimpleWrapper() {
    ResponseTypeDescriptor descriptor =
        ResponseTypeDescriptor.simple(ServiceResponse.class, "data", "CustomerDto");
    Schema<?> wrapper = wrapperWithAllOfPayload("data");
    wrapper.addExtension(API_WRAPPER, true);
    wrapper.addExtension(API_WRAPPER_DATATYPE, "CustomerDto");

    OpenAPI openApi = openApi(schema("ServiceResponseCustomerDto", wrapper));
    Set<ResponseTypeDescriptor> descriptors = Set.of(descriptor);

    assertDoesNotThrow(() -> guard.validate(openApi, descriptors));
  }

  @Test
  @DisplayName("validate -> should pass for valid container wrapper")
  void validate_shouldPass_forValidContainerWrapper() {
    ResponseTypeDescriptor descriptor =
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

    Schema<?> wrapper = wrapperWithAllOfPayload("data");
    wrapper.addExtension(API_WRAPPER, true);
    wrapper.addExtension(API_WRAPPER_DATATYPE, "PageCustomerDto");
    wrapper.addExtension(DATA_CONTAINER, "Page");
    wrapper.addExtension(DATA_ITEM, "CustomerDto");

    OpenAPI openApi = openApi(schema("ServiceResponsePageCustomerDto", wrapper));
    Set<ResponseTypeDescriptor> descriptors = Set.of(descriptor);

    assertDoesNotThrow(() -> guard.validate(openApi, descriptors));
  }

  @Test
  @DisplayName("validate -> should pass when descriptors are empty")
  void validate_shouldPass_whenDescriptorsEmpty() {
    OpenAPI openApi = openApi();
    Set<ResponseTypeDescriptor> descriptors = Set.of();

    assertDoesNotThrow(() -> guard.validate(openApi, descriptors));
  }

  @ParameterizedTest
  @MethodSource("componentsWithoutSchemas")
  @DisplayName("validate -> should pass without schemas when descriptors are empty")
  void validate_shouldPass_whenSchemasMissingAndDescriptorsEmpty(Components components) {
    OpenAPI openApi = new OpenAPI().components(components);

    assertDoesNotThrow(() -> guard.validate(openApi, Set.of()));
    assertSame(components, openApi.getComponents());
  }

  @Test
  @DisplayName("validate -> should pass when descriptors are null")
  void validate_shouldPass_whenDescriptorsNull() {
    OpenAPI openApi = openApi();

    assertDoesNotThrow(() -> guard.validate(openApi, null));
  }

  @ParameterizedTest
  @MethodSource("componentsWithoutSchemas")
  @DisplayName("validate -> should fail without schemas when a descriptor requires a wrapper")
  void validate_shouldFail_whenSchemasMissing(Components components) {
    OpenAPI openApi = new OpenAPI().components(components);
    Set<ResponseTypeDescriptor> descriptors =
        Set.of(ResponseTypeDescriptor.simple(ServiceResponse.class, "data", "CustomerDto"));

    OpenApiContractValidationException ex = validateExpectingFailure(openApi, descriptors);

    assertEquals("OpenAPI components.schemas is missing", ex.getMessage());
  }

  @Test
  @DisplayName("validate -> should fail without schemas when descriptors are null")
  void validate_shouldFail_whenSchemasMissingAndDescriptorsNull() {
    var ex = validateExpectingFailure(new OpenAPI(), null);

    assertEquals("OpenAPI components.schemas is missing", ex.getMessage());
  }

  private static Components[] componentsWithoutSchemas() {
    return new Components[] {null, new Components()};
  }

  @Test
  @DisplayName("validate -> should fail when wrapper schema is missing")
  void validate_shouldFail_whenWrapperMissing() {
    ResponseTypeDescriptor descriptor =
        ResponseTypeDescriptor.simple(ServiceResponse.class, "data", "CustomerDto");

    OpenAPI openApi = openApi();
    Set<ResponseTypeDescriptor> descriptors = Set.of(descriptor);

    OpenApiContractValidationException ex = validateExpectingFailure(openApi, descriptors);

    assertTrue(ex.getMessage().contains("Missing required wrapper schema"));
    assertTrue(ex.getMessage().contains("ServiceResponseCustomerDto"));
  }

  @Test
  @DisplayName("validate -> should fail when wrapper extensions are missing")
  void validate_shouldFail_whenExtensionsMissing() {
    ResponseTypeDescriptor descriptor =
        ResponseTypeDescriptor.simple(ServiceResponse.class, "data", "CustomerDto");

    Schema<?> wrapper = wrapperWithAllOfPayload("data");
    OpenAPI openApi = openApi(schema("ServiceResponseCustomerDto", wrapper));
    Set<ResponseTypeDescriptor> descriptors = Set.of(descriptor);

    OpenApiContractValidationException ex = validateExpectingFailure(openApi, descriptors);

    assertTrue(ex.getMessage().contains("missing required extensions"));
  }

  @Test
  @DisplayName("validate -> should fail when x-api-wrapper is invalid")
  void validate_shouldFail_whenApiWrapperInvalid() {
    ResponseTypeDescriptor descriptor =
        ResponseTypeDescriptor.simple(ServiceResponse.class, "data", "CustomerDto");

    Schema<?> wrapper = wrapperWithAllOfPayload("data");
    wrapper.addExtension(API_WRAPPER, false);
    wrapper.addExtension(API_WRAPPER_DATATYPE, "CustomerDto");

    OpenAPI openApi = openApi(schema("ServiceResponseCustomerDto", wrapper));
    Set<ResponseTypeDescriptor> descriptors = Set.of(descriptor);

    OpenApiContractValidationException ex = validateExpectingFailure(openApi, descriptors);

    assertTrue(ex.getMessage().contains("invalid extension: " + API_WRAPPER));
  }

  @Test
  @DisplayName("validate -> should fail when x-api-wrapper-datatype is invalid")
  void validate_shouldFail_whenDatatypeInvalid() {
    ResponseTypeDescriptor descriptor =
        ResponseTypeDescriptor.simple(ServiceResponse.class, "data", "CustomerDto");

    Schema<?> wrapper = wrapperWithAllOfPayload("data");
    wrapper.addExtension(API_WRAPPER, true);
    wrapper.addExtension(API_WRAPPER_DATATYPE, "WrongDto");

    OpenAPI openApi = openApi(schema("ServiceResponseCustomerDto", wrapper));
    Set<ResponseTypeDescriptor> descriptors = Set.of(descriptor);

    OpenApiContractValidationException ex = validateExpectingFailure(openApi, descriptors);

    assertTrue(ex.getMessage().contains("invalid extension: " + API_WRAPPER_DATATYPE));
  }

  @Test
  @DisplayName("validate -> should fail when payload property is missing in allOf wrapper")
  void validate_shouldFail_whenPayloadMissingInAllOfWrapper() {
    ResponseTypeDescriptor descriptor =
        ResponseTypeDescriptor.simple(ServiceResponse.class, "data", "CustomerDto");

    Schema<?> wrapper = wrapperWithAllOfPayload("payload");
    wrapper.addExtension(API_WRAPPER, true);
    wrapper.addExtension(API_WRAPPER_DATATYPE, "CustomerDto");

    OpenAPI openApi = openApi(schema("ServiceResponseCustomerDto", wrapper));
    Set<ResponseTypeDescriptor> descriptors = Set.of(descriptor);

    OpenApiContractValidationException ex = validateExpectingFailure(openApi, descriptors);

    assertTrue(ex.getMessage().contains("must define 'data' property"));
  }

  @Test
  @DisplayName(
      "validate -> should fail when payload property is missing in direct properties wrapper")
  void validate_shouldFail_whenPayloadMissingInDirectWrapper() {
    ResponseTypeDescriptor descriptor =
        ResponseTypeDescriptor.simple(ServiceResponse.class, "data", "CustomerDto");

    ObjectSchema wrapper = new ObjectSchema();
    wrapper.addProperty("payload", new Schema<>());
    wrapper.addExtension(API_WRAPPER, true);
    wrapper.addExtension(API_WRAPPER_DATATYPE, "CustomerDto");

    OpenAPI openApi = openApi(schema("ServiceResponseCustomerDto", wrapper));
    Set<ResponseTypeDescriptor> descriptors = Set.of(descriptor);

    OpenApiContractValidationException ex = validateExpectingFailure(openApi, descriptors);

    assertTrue(ex.getMessage().contains("must define 'data' property"));
  }

  @Test
  @DisplayName("validate -> should fail when container extensions are missing")
  void validate_shouldFail_whenContainerExtensionsMissing() {
    ResponseTypeDescriptor descriptor =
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

    Schema<?> wrapper = wrapperWithAllOfPayload("data");
    wrapper.addExtension(API_WRAPPER, true);
    wrapper.addExtension(API_WRAPPER_DATATYPE, "PageCustomerDto");

    OpenAPI openApi = openApi(schema("ServiceResponsePageCustomerDto", wrapper));
    Set<ResponseTypeDescriptor> descriptors = Set.of(descriptor);

    OpenApiContractValidationException ex = validateExpectingFailure(openApi, descriptors);

    assertTrue(ex.getMessage().contains("invalid extension: " + DATA_CONTAINER));
  }

  @Test
  @DisplayName("validate -> should fail when x-data-container is invalid")
  void validate_shouldFail_whenContainerInvalid() {
    ResponseTypeDescriptor descriptor =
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

    Schema<?> wrapper = wrapperWithAllOfPayload("data");
    wrapper.addExtension(API_WRAPPER, true);
    wrapper.addExtension(API_WRAPPER_DATATYPE, "PageCustomerDto");
    wrapper.addExtension(DATA_CONTAINER, "Slice");
    wrapper.addExtension(DATA_ITEM, "CustomerDto");

    OpenAPI openApi = openApi(schema("ServiceResponsePageCustomerDto", wrapper));
    Set<ResponseTypeDescriptor> descriptors = Set.of(descriptor);

    OpenApiContractValidationException ex = validateExpectingFailure(openApi, descriptors);

    assertTrue(ex.getMessage().contains("invalid extension: " + DATA_CONTAINER));
  }

  @Test
  @DisplayName("validate -> should fail when x-data-item is invalid")
  void validate_shouldFail_whenItemInvalid() {
    ResponseTypeDescriptor descriptor =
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
    Schema<?> wrapper = wrapperWithAllOfPayload("data");
    wrapper.addExtension(API_WRAPPER, true);
    wrapper.addExtension(API_WRAPPER_DATATYPE, "PageCustomerDto");
    wrapper.addExtension(DATA_CONTAINER, "Page");
    wrapper.addExtension(DATA_ITEM, "OrderDto");

    OpenAPI openApi = openApi(schema("ServiceResponsePageCustomerDto", wrapper));
    Set<ResponseTypeDescriptor> descriptors = Set.of(descriptor);

    OpenApiContractValidationException ex = validateExpectingFailure(openApi, descriptors);

    assertTrue(ex.getMessage().contains("invalid extension: " + DATA_ITEM));
  }

  private OpenApiContractValidationException validateExpectingFailure(
      OpenAPI openApi, Set<ResponseTypeDescriptor> descriptors) {
    return assertThrows(
        OpenApiContractValidationException.class, () -> guard.validate(openApi, descriptors));
  }

  private OpenAPI openApi(NamedSchema... namedSchemas) {
    Map<String, Schema> schemas = new LinkedHashMap<>();
    for (NamedSchema namedSchema : namedSchemas) {
      schemas.put(namedSchema.name(), namedSchema.schema());
    }
    return new OpenAPI().components(new Components().schemas(schemas));
  }

  private NamedSchema schema(String name, Schema<?> schema) {
    schema.setName(name);
    return new NamedSchema(name, schema);
  }

  private Schema<?> wrapperWithAllOfPayload(String payloadPropertyName) {
    ObjectSchema payloadPart = new ObjectSchema();
    payloadPart.addProperty(payloadPropertyName, new Schema<>());

    ComposedSchema wrapper = new ComposedSchema();
    wrapper.addAllOfItem(new Schema<>().$ref("#/components/schemas/ServiceResponse"));
    wrapper.addAllOfItem(payloadPart);
    return wrapper;
  }

  private record NamedSchema(String name, Schema<?> schema) {}
}
