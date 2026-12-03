package io.github.blueprintplatform.openapi.generics.server.core.schema;

import io.github.blueprintplatform.openapi.generics.server.core.introspection.ResponseTypeDescriptor;
import io.github.blueprintplatform.openapi.generics.server.core.schema.constant.VendorExtensions;
import io.github.blueprintplatform.openapi.generics.server.exception.OpenApiProjectionException;
import io.swagger.v3.oas.models.media.Schema;
import java.util.Map;

/**
 * Applies canonical wrapper metadata to generated OpenAPI wrapper schemas.
 *
 * <p>Enriches projected response wrapper schemas with the vendor extensions required by the OpenAPI
 * Generics code generation contract.
 */
public final class WrapperSchemaMetadataApplier {

  private WrapperSchemaMetadataApplier() {}

  /**
   * Applies the wrapper marker, envelope identity, and payload type to a component schema.
   *
   * @param schemas OpenAPI component schemas
   * @param descriptor discovered response shape
   * @return the updated wrapper schema
   * @throws OpenApiProjectionException if the expected wrapper schema is missing
   */
  // Callers consume heterogeneous Swagger schema types through their shared API.
  @SuppressWarnings({"rawtypes", "java:S1452"})
  public static Schema<?> apply(Map<String, Schema> schemas, ResponseTypeDescriptor descriptor) {

    String wrapperName = descriptor.envelopeType().getSimpleName() + descriptor.dataRefName();
    Schema<?> wrapper = schemas.get(wrapperName);

    if (wrapper == null) {
      throw new OpenApiProjectionException("Missing wrapper schema: " + wrapperName);
    }

    wrapper.addExtension(VendorExtensions.API_WRAPPER, Boolean.TRUE);
    wrapper.addExtension(
        VendorExtensions.API_WRAPPER_TYPE, descriptor.envelopeType().getCanonicalName());
    wrapper.addExtension(VendorExtensions.API_WRAPPER_DATATYPE, descriptor.dataRefName());

    return wrapper;
  }
}
