package io.github.blueprintplatform.openapi.generics.codegen.contract;

/**
 * Vendor extension keys consumed and produced by the generics-aware Java code generator.
 *
 * <p>Canonical OpenAPI metadata is read directly from generated schemas. Additional derived
 * metadata is produced for use by the Java model templates.
 */
public final class CodegenVendorExtensions {

  /** Marks a response envelope binding. */
  public static final String API_WRAPPER = "x-api-wrapper";

  /** Fully qualified Java envelope type. */
  public static final String API_WRAPPER_TYPE = "x-api-wrapper-type";

  /** OpenAPI schema name of the envelope payload. */
  public static final String API_WRAPPER_DATATYPE = "x-api-wrapper-datatype";

  /** Semantic name of the payload container. */
  public static final String DATA_CONTAINER = "x-data-container";

  /** Fully qualified Java container type. */
  public static final String DATA_CONTAINER_TYPE = "x-data-container-type";

  /** OpenAPI schema name of the container item. */
  public static final String DATA_ITEM = "x-data-item";

  /** Keeps the schema available while suppressing Java model generation. */
  public static final String IGNORE_MODEL = "x-ignore-model";

  /** Derived import for the Java envelope used by the wrapper template. */
  public static final String ENVELOPE_IMPORT = "x-envelope-import";

  /** Derived simple envelope class name used by the wrapper template. */
  public static final String ENVELOPE_TYPE = "x-envelope-type";

  /** Derived import for an external payload or item type. */
  public static final String EXTRA_IMPORTS = "x-extra-imports";

  private CodegenVendorExtensions() {}
}
