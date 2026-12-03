package io.github.blueprintplatform.openapi.generics.server.core.introspection;

import io.github.blueprintplatform.openapi.generics.server.core.introspection.container.descriptor.SupportedContainerDescriptor;
import java.util.Objects;

/**
 * Describes a supported response shape discovered during introspection.
 *
 * <p>For container responses, {@code dataRefName} follows the OpenAPI schema name produced by
 * springdoc, {@code container} preserves the Java container identity discovered during
 * introspection, and {@code itemRefName} represents the contained item schema name.
 */
public final class ResponseTypeDescriptor {

  private final Class<?> envelopeType;
  private final String payloadPropertyName;
  private final String dataRefName;
  private final SupportedContainerDescriptor container;
  private final String itemRefName;

  private ResponseTypeDescriptor(
      Class<?> envelopeType,
      String payloadPropertyName,
      String dataRefName,
      SupportedContainerDescriptor container,
      String itemRefName) {
    this.envelopeType = envelopeType;
    this.payloadPropertyName = payloadPropertyName;
    this.dataRefName = dataRefName;
    this.container = container;
    this.itemRefName = itemRefName;
  }

  /**
   * Describes an envelope with a direct payload.
   *
   * @param envelopeType Java envelope class
   * @param payloadPropertyName wrapper property holding the payload
   * @param dataRefName payload schema name
   * @return the direct-payload response descriptor
   */
  public static ResponseTypeDescriptor simple(
      Class<?> envelopeType, String payloadPropertyName, String dataRefName) {
    return new ResponseTypeDescriptor(envelopeType, payloadPropertyName, dataRefName, null, null);
  }

  /**
   * Describes an envelope with a generic container payload.
   *
   * @param envelopeType Java envelope class
   * @param payloadPropertyName wrapper property holding the payload
   * @param container descriptor for the Java container
   * @param itemRefName item schema name
   * @return the container response descriptor with its derived payload schema name
   */
  public static ResponseTypeDescriptor container(
      Class<?> envelopeType,
      String payloadPropertyName,
      SupportedContainerDescriptor container,
      String itemRefName) {
    return new ResponseTypeDescriptor(
        envelopeType,
        payloadPropertyName,
        container.schemaName() + itemRefName,
        container,
        itemRefName);
  }

  /** {@return the Java envelope class} */
  public Class<?> envelopeType() {
    return envelopeType;
  }

  /** {@return the wrapper property holding the payload} */
  public String payloadPropertyName() {
    return payloadPropertyName;
  }

  /** {@return the OpenAPI schema name of the payload} */
  public String dataRefName() {
    return dataRefName;
  }

  /** {@return the Java container descriptor, or {@code null} for a direct payload} */
  public SupportedContainerDescriptor container() {
    return container;
  }

  /** {@return the semantic container name, or {@code null} for a direct payload} */
  public String containerName() {
    return container != null ? container.containerName() : null;
  }

  /** {@return the Java container class name, or {@code null} for a direct payload} */
  public String containerTypeName() {
    return container != null ? container.containerTypeName() : null;
  }

  /** {@return the item schema name, or {@code null} for a direct payload} */
  public String itemRefName() {
    return itemRefName;
  }

  /** {@return whether both a container descriptor and an item schema name are present} */
  public boolean isContainer() {
    return container != null && itemRefName != null;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof ResponseTypeDescriptor that)) return false;
    return Objects.equals(envelopeType, that.envelopeType)
        && Objects.equals(payloadPropertyName, that.payloadPropertyName)
        && Objects.equals(dataRefName, that.dataRefName)
        && Objects.equals(container, that.container)
        && Objects.equals(itemRefName, that.itemRefName);
  }

  @Override
  public int hashCode() {
    return Objects.hash(envelopeType, payloadPropertyName, dataRefName, container, itemRefName);
  }

  @Override
  public String toString() {
    return "ResponseTypeDescriptor{"
        + "envelopeType="
        + (envelopeType != null ? envelopeType.getSimpleName() : "null")
        + ", payloadPropertyName='"
        + payloadPropertyName
        + '\''
        + ", dataRefName='"
        + dataRefName
        + '\''
        + ", containerName='"
        + containerName()
        + '\''
        + ", containerTypeName='"
        + containerTypeName()
        + '\''
        + ", itemRefName='"
        + itemRefName
        + '\''
        + '}';
  }
}
