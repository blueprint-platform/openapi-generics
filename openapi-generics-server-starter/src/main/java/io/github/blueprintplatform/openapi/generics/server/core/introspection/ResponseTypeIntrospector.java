package io.github.blueprintplatform.openapi.generics.server.core.introspection;

import io.github.blueprintplatform.openapi.generics.server.core.introspection.container.descriptor.SupportedContainerDescriptor;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Future;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ResolvableType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.async.DeferredResult;
import org.springframework.web.context.request.async.WebAsyncTask;

/**
 * Introspects generic response types and produces descriptors used during OpenAPI projection.
 *
 * <p>Recognizes the configured response envelope, supported generic container contracts, and
 * payload types after unwrapping common asynchronous response wrappers.
 */
public final class ResponseTypeIntrospector {

  private static final Logger log = LoggerFactory.getLogger(ResponseTypeIntrospector.class);
  private static final int MAX_UNWRAP_DEPTH = 8;
  private static final String SCHEMA_ANNOTATION = "io.swagger.v3.oas.annotations.media.Schema";

  private final Class<?> envelopeType;
  private final Set<SupportedContainerDescriptor> supportedContainers;
  private final String payloadPropertyName;

  /**
   * Creates an introspector for the configured envelope and containers.
   *
   * @param policy envelope and container matching policy
   */
  public ResponseTypeIntrospector(ResponseIntrospectionPolicy policy) {
    this.envelopeType = policy.envelopeType();
    this.supportedContainers = policy.supportedContainers();
    this.payloadPropertyName = policy.payloadPropertyName();
  }

  /**
   * Extracts the response shape when the type matches a supported envelope.
   *
   * @param type response type to inspect
   * @return the discovered descriptor, or an empty result if the type cannot be described
   */
  public Optional<ResponseTypeDescriptor> extract(ResolvableType type) {
    type = unwrap(type);

    Class<?> raw = type.resolve();
    if (raw == null || !envelopeType.isAssignableFrom(raw)) {
      return Optional.empty();
    }

    ResolvableType dataType = type.getGeneric(0);
    Optional<ResponseTypeDescriptor> descriptorOpt = buildDescriptor(dataType);

    if (log.isDebugEnabled()) {
      log.debug(
          "Introspected type [{}]: envelopeType={}, dataType={}, descriptor={}, dataRefName={}",
          safeToString(type),
          envelopeType.getSimpleName(),
          safeToString(dataType),
          descriptorOpt.map(Object::toString).orElse("<empty>"),
          descriptorOpt.map(ResponseTypeDescriptor::dataRefName).orElse("<empty>"));
    }

    return descriptorOpt;
  }

  private ResolvableType unwrap(ResolvableType type) {
    for (int i = 0; i < MAX_UNWRAP_DEPTH; i++) {
      Class<?> raw = type.resolve();

      if (raw == null || envelopeType.isAssignableFrom(raw)) {
        return type;
      }

      ResolvableType next = nextLayer(type, raw);
      if (next == null) {
        return type;
      }

      type = next;
    }

    return type;
  }

  private ResolvableType nextLayer(ResolvableType current, Class<?> raw) {
    if (ResponseEntity.class.isAssignableFrom(raw)) {
      return current.getGeneric(0);
    }

    if (CompletionStage.class.isAssignableFrom(raw) || Future.class.isAssignableFrom(raw)) {
      return current.getGeneric(0);
    }

    if (DeferredResult.class.isAssignableFrom(raw) || WebAsyncTask.class.isAssignableFrom(raw)) {
      return current.getGeneric(0);
    }

    return null;
  }

  private Optional<ResponseTypeDescriptor> buildDescriptor(ResolvableType dataType) {
    Class<?> raw = dataType.resolve();
    if (raw == null) {
      return Optional.empty();
    }

    Optional<ResponseTypeDescriptor> containerDescriptor = buildContainerDescriptor(dataType, raw);
    if (containerDescriptor.isPresent()) {
      return containerDescriptor;
    }

    if (!dataType.hasGenerics() && isSupportedPayloadType(raw)) {
      return Optional.of(
          ResponseTypeDescriptor.simple(envelopeType, payloadPropertyName, raw.getSimpleName()));
    }

    return Optional.empty();
  }

  private Optional<ResponseTypeDescriptor> buildContainerDescriptor(
      ResolvableType dataType, Class<?> raw) {
    for (SupportedContainerDescriptor container : supportedContainers) {
      if (!container.matches(raw)) {
        continue;
      }

      ResolvableType itemType = safeGeneric(dataType);

      if (itemType.hasGenerics()) {
        return Optional.empty();
      }

      Class<?> itemRaw = itemType.resolve();
      if (!isSupportedPayloadType(itemRaw)) {
        return Optional.empty();
      }

      return Optional.of(
          ResponseTypeDescriptor.container(
              envelopeType, payloadPropertyName, container, itemRaw.getSimpleName()));
    }

    return Optional.empty();
  }

  private boolean isSupportedPayloadType(Class<?> type) {
    if (type == null) {
      return false;
    }

    if (!type.isEnum()) {
      return true;
    }

    return isEnumAsRefEnabled(type);
  }

  private boolean isEnumAsRefEnabled(Class<?> enumType) {
    for (Annotation annotation : enumType.getAnnotations()) {
      if (!SCHEMA_ANNOTATION.equals(annotation.annotationType().getName())) {
        continue;
      }

      try {
        Method enumAsRef = annotation.annotationType().getMethod("enumAsRef");
        Object value = enumAsRef.invoke(annotation);
        return Boolean.TRUE.equals(value);
      } catch (ReflectiveOperationException ignored) {
        return false;
      }
    }

    return false;
  }

  private ResolvableType safeGeneric(ResolvableType type) {
    if (!type.hasGenerics()) {
      return ResolvableType.NONE;
    }

    return type.getGeneric(0);
  }

  private String safeToString(ResolvableType type) {
    try {
      return String.valueOf(type);
    } catch (Exception ignored) {
      return "<unprintable>";
    }
  }
}
