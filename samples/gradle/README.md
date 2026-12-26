# Gradle adoption sample

[`customer-service`](customer-service/README.md) is the canonical Gradle-first Spring Boot 4 stack.

```text
Producer → committed OpenAPI spec
  → generated RestClient → consumer
```

The four-module build includes two web applications, a shared DTO module and a reusable client library.
The consumer calls the producer through the generated RestClient. Acceptance tests exercise direct
and paged responses and upstream errors over real HTTP. The client uses Bring Your Own Contract (BYOC)
to reuse the shared DTO. The build checks generated-source registration and normalization, and verifies
configuration-cache reuse on a second clean build.

The stack's `client` module supersedes the standalone `customer-service-client` example and retains
its custom `GenerateTask` and BYOC setup. The [sample catalog](../README.md) covers application-owned
envelopes, custom containers, transport and multi-spec generation. The
[Gradle plugin tests](../../openapi-generics-gradle-plugin/README.md#repository-verification-and-development)
also cover multiple and mixed generation tasks.

[Build, run and verify the Gradle stack](customer-service/README.md#repository-development-bootstrap)
with JDK 25.
