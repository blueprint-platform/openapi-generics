package io.github.blueprintplatform.openapi.generics.codegen.filtering;

import static io.github.blueprintplatform.openapi.generics.codegen.contract.CodegenVendorExtensions.IGNORE_MODEL;

import io.github.blueprintplatform.openapi.generics.codegen.external.ExternalModelRegistry;
import io.swagger.v3.oas.models.media.Schema;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Decides whether a model should be excluded from generation.
 *
 * <p>A model is ignored if:
 *
 * <ul>
 *   <li>{@code x-ignore-model=true} is present in schema extensions
 *   <li>it is registered as an external model
 * </ul>
 *
 * <p>Also keeps track of ignored models for later filtering steps.
 */
public class ModelIgnoreDecider {

  private static final Logger log = LoggerFactory.getLogger(ModelIgnoreDecider.class);

  private final Set<String> ignored = new HashSet<>();
  private final ExternalModelRegistry registry;

  /**
   * Creates an ignore decider with no models marked as ignored.
   *
   * @param registry external model mappings used by the ignore rules
   */
  public ModelIgnoreDecider(ExternalModelRegistry registry) {
    this.registry = registry;
  }

  /**
   * Evaluates ignore rules for a model.
   *
   * @param name OpenAPI model name
   * @param model schema whose extensions are checked, if available
   * @return whether the schema is marked for exclusion or has an external mapping
   */
  @SuppressWarnings("rawtypes")
  public boolean shouldIgnore(String name, Schema model) {
    boolean byExtension = isIgnoredByExtension(model);
    boolean byExternal = registry.isExternal(name);

    if (byExtension) {
      log.debug("Model ignored by extension (x-ignore-model): {}", name);
    } else if (byExternal) {
      log.debug("Model ignored as external model: {}", name);
    }

    return byExtension || byExternal;
  }

  /**
   * Marks the model as ignored for later filtering steps.
   *
   * @param name OpenAPI model name
   */
  public void markIgnored(String name) {
    ignored.add(name);
    log.debug("Marked model as ignored: {}", name);
  }

  /**
   * Checks whether the model has been marked as ignored.
   *
   * @param name OpenAPI model name
   * @return whether a prior step marked the model as ignored
   */
  public boolean isIgnored(String name) {
    return ignored.contains(name);
  }

  @SuppressWarnings("rawtypes")
  private boolean isIgnoredByExtension(Schema model) {
    if (model == null) return false;

    Map ext = model.getExtensions();
    return ext != null && Boolean.TRUE.equals(ext.get(IGNORE_MODEL));
  }
}
