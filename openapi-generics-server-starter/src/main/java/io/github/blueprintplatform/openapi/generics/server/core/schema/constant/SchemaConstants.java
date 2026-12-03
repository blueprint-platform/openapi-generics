package io.github.blueprintplatform.openapi.generics.server.core.schema.constant;

/** Names and component reference syntax used during OpenAPI schema projection. */
public final class SchemaConstants {

  /** Prefix for references to a schema in the OpenAPI component map. */
  public static final String COMPONENT_SCHEMA_REF_PREFIX = "#/components/schemas/";

  /** OpenAPI type name for an object schema. */
  public static final String TYPE_OBJECT = "object";

  /** OpenAPI type name for an array schema. */
  public static final String TYPE_ARRAY = "array";

  /** Item collection property on the shared page schema. */
  public static final String PROPERTY_CONTENT = "content";

  private SchemaConstants() {}
}
