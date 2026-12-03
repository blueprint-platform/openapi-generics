package io.github.blueprintplatform.openapi.generics.codegen.external;

import static io.github.blueprintplatform.openapi.generics.codegen.contract.CodegenProperties.RESPONSE_CONTRACT_PREFIX;

import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Holds mappings between OpenAPI model names and external Java types (FQCN).
 *
 * <p>Used to prevent generation of shared contract models and reference them instead.
 *
 * <p>Configuration format:
 *
 * <pre>
 * openapi-generics.response-contract.CustomerDto=io.example.contract.CustomerDto
 * </pre>
 */
public class ExternalModelRegistry {

  /** Creates an empty external model registry. */
  public ExternalModelRegistry() {
    // The field initializer creates an empty map for registrations made during generator setup.
  }

  private static final Logger log = LoggerFactory.getLogger(ExternalModelRegistry.class);

  private final Map<String, String> externalModels = new HashMap<>();

  /**
   * Registers external models from generator additional properties.
   *
   * @param additionalProperties generator properties containing external contract mappings
   */
  public void register(Map<String, Object> additionalProperties) {
    if (additionalProperties == null || additionalProperties.isEmpty()) {
      return;
    }

    additionalProperties.forEach(this::registerIfExternalModelProperty);
  }

  private void registerIfExternalModelProperty(String key, Object raw) {
    if (key == null || !key.startsWith(RESPONSE_CONTRACT_PREFIX)) {
      return;
    }

    String modelName = key.substring(RESPONSE_CONTRACT_PREFIX.length());
    String fqcn = normalizeFqcn(modelName, raw);

    if (fqcn != null) {
      externalModels.put(modelName, fqcn);
      log.debug("Registered external model: {} -> {}", modelName, fqcn);
    }
  }

  private String normalizeFqcn(String modelName, Object raw) {
    if (raw == null) {
      log.warn("Skipping external model '{}' because value is null", modelName);
      return null;
    }

    String fqcn = String.valueOf(raw).trim();

    if (fqcn.isEmpty() || "null".equalsIgnoreCase(fqcn)) {
      log.warn(
          "Skipping external model '{}' because configured FQCN is empty or 'null'", modelName);
      return null;
    }

    if (!fqcn.contains(".")) {
      log.warn(
          "Skipping external model '{}' because value '{}' does not appear to be a fully-qualified"
              + " class name",
          modelName,
          fqcn);
      return null;
    }

    return fqcn;
  }

  /**
   * Checks whether a model has a registered Java type.
   *
   * @param modelName OpenAPI model name
   * @return whether an external mapping exists
   */
  public boolean isExternal(String modelName) {
    return externalModels.containsKey(modelName);
  }

  /**
   * Looks up the Java type for an external model.
   *
   * @param modelName OpenAPI model name
   * @return the fully qualified class name, or {@code null} if unmapped
   */
  public String getFqcn(String modelName) {
    return externalModels.get(modelName);
  }
}
