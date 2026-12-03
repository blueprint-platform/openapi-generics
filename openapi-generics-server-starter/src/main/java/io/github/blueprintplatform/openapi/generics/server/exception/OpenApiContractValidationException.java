package io.github.blueprintplatform.openapi.generics.server.exception;

/**
 * Raised when the generated OpenAPI document violates the contract expected by OpenAPI Generics.
 *
 * <p>Typical failures include missing wrapper schemas, missing or inconsistent vendor extensions,
 * and required wrapper properties that are not present in the projected OpenAPI contract.
 */
public final class OpenApiContractValidationException extends OpenApiGenericsServerException {

  /**
   * Reports an invalid projected wrapper contract.
   *
   * @param message diagnostic message
   */
  public OpenApiContractValidationException(String message) {
    super(message);
  }

  /**
   * Reports an invalid projected wrapper contract and retains its cause.
   *
   * @param message diagnostic message
   * @param cause underlying failure
   */
  public OpenApiContractValidationException(String message, Throwable cause) {
    super(message, cause);
  }
}
