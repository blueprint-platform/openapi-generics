package io.github.blueprintplatform.openapi.generics.server.exception;

/**
 * Raised when OpenAPI projection cannot be completed because the expected schema structure cannot
 * be produced or resolved.
 *
 * <p>Typical failures include missing projected wrapper schemas or inconsistent schema state
 * encountered while enriching the generated OpenAPI document.
 */
public final class OpenApiProjectionException extends OpenApiGenericsServerException {

  /**
   * Reports an OpenAPI projection failure.
   *
   * @param message diagnostic message
   */
  public OpenApiProjectionException(String message) {
    super(message);
  }

  /**
   * Reports an OpenAPI projection failure and retains its cause.
   *
   * @param message diagnostic message
   * @param cause underlying failure
   */
  public OpenApiProjectionException(String message, Throwable cause) {
    super(message, cause);
  }
}
