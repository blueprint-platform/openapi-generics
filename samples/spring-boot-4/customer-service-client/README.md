# Boot 4 customer client library

A reusable RestClient library around the committed producer spec. Consumers call `CustomerClientAdapter`;
generated `CustomerControllerApi`, invoker setup and wrapper classes stay inside the library.

1. The consumer's service and remote client call `CustomerClientAdapter`.
2. The library uses `CustomerClientAdapterImpl` and `CustomerApiClientConfig` to invoke the
   generated RestClient.
3. The generated RestClient calls the producer.

<a id="what-this-sample-actually-does"></a>

## Generation and adapter behavior

- The Maven parent prepares `java-generics-contract` templates and generated-source compilation.
- Generation reads `../spec/customer-api-docs.yaml`; output is under
  `target/generated-sources/openapi/src/gen/java`.
- `CustomerDtoMapper` maps ordinary generated DTOs into the application-owned
  `io.github.blueprintplatform.contracts.customer.CustomerDto` returned by the adapter.
- The adapter accepts generated request DTOs for write operations. The consumer maps its own
  request types to them at the adapter call site. The generated API, invoker and response wrappers
  stay inside the library.
- `CustomerApiClientConfig` owns HTTP configuration and ProblemDetail status handling.
  `ApiProblemException` is the stable error boundary, including empty/non-JSON/unparsable fallbacks.

The sample uses Boot 4 / Jackson 3 options. The POM is the source of exact library/options/dependency values.

## Build and use

Follow the [repository sample setup](../../README.md#repository-build-and-local-runtime-setup), then from
this module run `mvn clean verify` with JDK 25. Surefire runs the adapter unit tests. Failsafe runs
`CustomerClientIT`, which exercises generated client HTTP calls and error handling against MockWebServer.

Use the stable adapter from the [consumer application](../customer-service-consumer/README.md). Its
read methods return shared envelope/page and domain DTO types; do not expose generated wrapper subclasses
as application contracts.

## Envelope ownership and optional DTO reuse

This producer uses `ServiceResponse`. If a producer selects BYOE (Bring Your Own Envelope), codegen reads its `x-api-wrapper-type`;
**do not configure `openapi-generics.envelope` on the client**. Supply the selected envelope dependency.

BYOC (Bring Your Own Contract) is optional: an existing DTO can instead be bound using its fully qualified Java class name (FQCN):
`openapi-generics.response-contract.CustomerDto=<FQCN>` plus its shared dependency. That is a different
reuse choice from the explicit mapper used here. See [client adoption](../../../docs/adoption/client-side-adoption.md#optional-reuse-existing-dtos-with-byoc)
and the [Gradle BYOC sample](../../gradle/customer-service/README.md).
