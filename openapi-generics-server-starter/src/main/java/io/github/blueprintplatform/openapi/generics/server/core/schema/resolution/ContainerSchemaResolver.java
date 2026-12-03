package io.github.blueprintplatform.openapi.generics.server.core.schema.resolution;

import io.swagger.v3.oas.models.media.Schema;
import java.util.Map;

/** Resolves the OpenAPI schema that represents a wrapper's container payload. */
public interface ContainerSchemaResolver {
  /**
   * Finds the container schema from the component map or wrapper property.
   *
   * @param schemas OpenAPI component schemas
   * @param dataRefName payload component name
   * @param wrapperName wrapper component name
   * @param payloadPropertyName property holding the wrapper payload
   * @return the resolved container schema, or {@code null} if unavailable
   */
  // Callers consume heterogeneous Swagger schema types through their shared API.
  @SuppressWarnings({"rawtypes", "java:S1452"})
  Schema<?> resolve(
      Map<String, Schema> schemas,
      String dataRefName,
      String wrapperName,
      String payloadPropertyName);
}
