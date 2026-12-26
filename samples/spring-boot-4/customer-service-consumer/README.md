# Boot 4 customer consumer web application

Expose customer operations through your own controller/service boundary while delegating remote calls
to the reusable client library:

```text
CustomerConsumerController → CustomerConsumerService
  → CustomerServiceClient → CustomerClientAdapter → generated RestClient → producer
```

The consumer owns its HTTP request DTOs. `CustomerRequestMapper` converts them to generated request
DTOs at the client adapter boundary. The client library configures the generated API and invoker and
maps generated response DTOs to shared types. Read responses use shared `ServiceResponse`, `Page` and
application `CustomerDto` types.

## Run and call

Install sample dependencies using the [sample setup](../../README.md#repository-build-and-local-runtime-setup).
Start the [producer](../customer-service/README.md), then run `mvn spring-boot:run` here with JDK 25.

```bash
curl -H 'API-Version: 1' http://localhost:8095/customer-service-consumer/customers/1
```

The default upstream is `http://localhost:8094/customer-service`. Override it through
`CUSTOMER_API_BASE_URL` / `customer.api.base-url`; consumer port/context path are in `application.yml`.
The command selects API version 1; Boot 4 MVC versioning is application configuration, not a platform contract requirement.

## Errors and verification

`CustomerConsumerExceptionHandler` maps the library's `ApiProblemException` to ProblemDetail and owns
its generic internal-error response. The consumer does not parse generated HTTP exception types.

Configured tests exercise consumer mapping/delegation; use real application calls above to inspect the
whole chain. Shared success-response JSON alone does not prove producer OpenAPI projection. The
[canonical Gradle acceptance tests](../../gradle/customer-service/README.md#build-and-acceptance-verification)
provide a separate automated consumer-endpoint-to-producer HTTP path.
