# Gradle customer application stack

Run a Spring MVC producer, a reusable Java client library and a consumer web application.
[Set up this checkout](#repository-development-bootstrap) or find the supported lines in the
[consumer compatibility policy](../../../docs/compatibility.md).

This development stack imports the [optional platform BOM](../../../openapi-generics-platform-bom/README.md)
in the producer to align its starter and contract dependencies. The producer selects Springdoc.
The client build selects the generation plugins.

## Modules and ownership

| Module | Responsibility |
| --- | --- |
| `contract` | Pure Java shared `CustomerDto`; owned by the application, with no framework dependency. |
| `producer` | Boot MVC application serving an in-memory customer directory and projecting Java response contracts through the server starter. |
| `client` | Reusable Java library: stable `CustomerClientAdapter`, Spring `CustomerApiClientConfig`, adapter implementation and generated RestClient. Its public API returns shared contracts and exposes a stable `ApiProblemException`. |
| `consumer` | Boot MVC application calling the library adapter through its own controller, service and remote client. |

### HTTP request path

1. **Consumer.** The HTTP caller reaches `CustomerConsumerController`. The controller calls
   `CustomerConsumerService` (`CustomerConsumerServiceImpl`), which delegates to `CustomerServiceClient`
   (`CustomerServiceClientImpl`).
2. **Client library.** `CustomerClientAdapter` (`CustomerClientAdapterImpl`) calls the producer through
   the generated `CustomersApi` and `ApiClient`.
3. **Producer.** `CustomerController` calls `CustomerService`.

Both application `main` methods only call `SpringApplication.run(...)`. Both applications stay running
and expose HTTP endpoints. Generated API/invoker types are implementation details of `client`; the
consumer never imports them. The consumer discovers client configuration through Spring scanning
and supplies `customer.base-url`.

The read-only application exposes `GET /customers/1` and `GET /customers` on both web applications.
The in-memory directory contains customer `1` (`Ada`); unknown IDs return 404. Responses use shared
`ServiceResponse<CustomerDto>` and `ServiceResponse<Page<CustomerDto>>` types. Bring Your Own Contract
(BYOC) binds the payload directly to the shared DTO, so these read-only operations can return it without
a separate DTO or mapper. The [Maven Boot 4 stack](../../spring-boot-4/customer-service-client/README.md)
shows explicit DTO mapping and a larger CRUD/search API.

## Client configuration and errors

The client exports the shared contracts through Gradle `api`. It compiles against Boot's RestClient
starter and the Jakarta annotation API with `compileOnly`, using a compile-only Boot BOM. The consumer
imports its own Boot BOM and supplies the Web and RestClient starters, including Jackson 3. The
client's own tests import the BOM and supply the RestClient starter on their test classpaths.
`CustomerApiClientConfig` clones the Boot-provided RestClient builder and installs a library-local
status handler. It does not modify the consumer's other RestClient builders.

Producer errors use RFC 9457 ProblemDetail responses; the producer spec documents the not-found
response and its ProblemDetail schema. Ordinary error-model generation remains upstream-owned. The client translates upstream HTTP failures to
`ApiProblemException`, retaining the HTTP status/title/detail for the sample's error contract. Empty or
malformed error bodies get a safe status-preserving fallback; transport/response-conversion failures
become 502. The consumer's `CustomerConsumerExceptionHandler` maps this stable exception to an
`application/problem+json` response and sets the outgoing problem instance URI. Invalid
consumer path parameters use Boot MVC's normal 400 ProblemDetail handling.

## Generation and reconstruction

1. The producer projects the Java contract into the committed `spec/customer-api-docs.json`.
2. The client build runs `generateCustomerClient` against that spec and normalizes the generated bindings.
3. The client library compiles and packages the bindings.

The root build selects the official generator plugin version. The client module configures generation. The platform
plugin provisions its matching codegen, discovers upstream templates from the running official
plugin, prepares selected tasks, registers generated sources/compilation dependencies and normalizes
output before task snapshots. The sample uses a custom `GenerateTask`, `java-generics-contract`,
RestClient/Jackson 3, BYOC and non-default `src/gen/java`. There are no manual source-set, compilation,
classpath or template wiring workarounds.

Generated wrappers bind concrete parameters around shared Java `ServiceResponse`, `Page` and
`CustomerDto`; they do not define new contract authorities. Client generation reads only the committed
spec and never starts the producer. Generated Java remains under
`client/build/generated/customer/src/gen/java` and is not committed.

## Repository development bootstrap

| Stack component | Reference versions |
| --- | --- |
| Build | Java 25 LTS, Gradle 9.9.4 |
| Web applications | Spring Boot 4.2.1, with Springdoc 3.3.1 in the producer |
| Client generation | OpenAPI Generator 7.28.0 |

Use JDK 25. From the repository root, install platform **1.4.0-SNAPSHOT** from this checkout.

```bash
mvn -pl openapi-generics-platform-bom,openapi-generics-server-starter,openapi-generics-java-codegen \
  -am install -DskipTests
```

This checkout uses `includeBuild` for the plugin and restricted `mavenLocal()` for platform artifacts.
The shared DTO is a Gradle project dependency. These are repository development mechanisms, not
release-consumer prerequisites. Standalone consumers use explicit plugin versions and release
repositories as shown in the [plugin guide](../../../openapi-generics-gradle-plugin/README.md).

## Build and acceptance verification

From this directory:

```bash
./gradlew clean build --no-build-cache --configuration-cache
./gradlew clean build --no-build-cache --configuration-cache
```

The second identical command must report configuration-cache reuse. Both runs regenerate sources,
compile and run tests after clean; build cache is disabled to prevent restored output from replacing
execution. CI checks that application class outputs are initially absent, then runs the same path
and explicitly asserts cache reuse and snapshot stability. Both application `bootJar` tasks declare
their main classes: Boot's automatic discovery otherwise probes output-directory existence during
configuration, making a fresh first build invalidate its own configuration cache.

Verification covers:

- Producer projection equals the committed snapshot semantically. Drift fails without overwriting the
  snapshot; independently generated output is retained under `producer/build/openapi/`.
- Generated bindings compile automatically, reuse shared models and preserve normalized wrapper
  inheritance/imports. The adapter interface exposes exact shared direct/paged contracts.
- `CustomerHttpTest` starts real producer and consumer web servers on separate random ports and calls
  the **consumer HTTP endpoints**. Direct/page results traverse controller → service → remote client →
  adapter → generated RestClient → producer. Exact shared payload/page types, values and metadata are
  checked after both HTTP hops. A separate adapter-level assertion preserves proof that upstream
  deserialization used the generated generic wrapper subclasses.
- Unknown producer IDs traverse the complete chain and become consumer 404 ProblemDetail responses;
  invalid consumer IDs produce 400. Client tests check status-preserving fallback for empty/malformed
  upstream errors and 502 translation for transport failures. These targeted error tests use a mock
  HTTP exchange; the successful and not-found acceptance paths use both real applications.

The client library also builds independently, without either application running:

```bash
./gradlew :client:build
```

## Run the web applications

In separate terminals:

```bash
./gradlew :producer:bootRun
```

```bash
./gradlew :consumer:bootRun
```

Producer defaults to port **8080**; consumer defaults to **8081**, with
`customer.base-url=http://localhost:8080`. Override application properties through normal Boot flags,
for example `:consumer:bootRun --args='--server.port=8082 --customer.base-url=http://localhost:8080'`.

Call the consumer:

```bash
curl http://localhost:8081/customers/1
curl http://localhost:8081/customers
curl -i http://localhost:8081/customers/999
```

The first two return shared contract JSON; the last returns a 404 ProblemDetail. Stop each application
normally when finished. Tests close their application contexts automatically.

## Intentional producer contract changes

Review the independently generated producer spec before an explicit snapshot update:

```bash
./gradlew :producer:test -PupdateOpenApiSnapshot=true --rerun-tasks
./gradlew clean build --no-build-cache --configuration-cache
git diff -- spec/customer-api-docs.json
```

The update flag is never part of ordinary verification. Fixed producer OpenAPI server metadata keeps
the snapshot independent of test ports; the adapter uses the configured runtime base URL.

Application-owned envelopes, custom containers, List/Set/async, multipart/binary/form transport, multiple specs/generators and
arbitrary template coverage remain in their existing dedicated verification areas.
