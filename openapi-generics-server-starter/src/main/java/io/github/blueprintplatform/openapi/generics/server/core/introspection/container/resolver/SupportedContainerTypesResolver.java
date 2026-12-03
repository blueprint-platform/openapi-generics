package io.github.blueprintplatform.openapi.generics.server.core.introspection.container.resolver;

import io.github.blueprintplatform.openapi.generics.server.core.introspection.container.descriptor.SupportedContainerDescriptor;
import java.util.Set;

/** Supplies the built-in containers recognized by response introspection. */
public interface SupportedContainerTypesResolver {

  /**
   * Returns the supported container descriptors.
   *
   * @return descriptors used to match and project container types
   */
  Set<SupportedContainerDescriptor> resolve();
}
