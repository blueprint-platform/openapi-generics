# Gradle adoption sample

[`customer-service`](customer-service/README.md) is the canonical Gradle-first Spring Boot 4 stack.
The producer publishes the committed OpenAPI spec, the client library generates RestClient bindings
from it, and the consumer uses the library.

The build includes two web applications, a shared DTO module and a reusable client library.
The consumer calls the producer through the generated RestClient. Acceptance tests exercise direct
and paged responses and upstream errors over real HTTP. The client uses BYOC to reuse the shared DTO.

[Build, run and verify the Gradle stack](customer-service/README.md#repository-development-bootstrap)
with JDK 25. See the [sample catalog](../README.md) for application-owned envelopes, custom containers,
transport and multi-spec generation.
