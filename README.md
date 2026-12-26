<h1 align="center">OpenAPI Generics for Spring Boot</h1>

<p align="center">
  <a href="https://github.com/blueprint-platform/openapi-generics/actions/workflows/build.yml"><img src="https://github.com/blueprint-platform/openapi-generics/actions/workflows/build.yml/badge.svg" alt="Build" /></a>
  <a href="https://github.com/blueprint-platform/openapi-generics/actions/workflows/codeql.yml"><img src="https://github.com/blueprint-platform/openapi-generics/actions/workflows/codeql.yml/badge.svg" alt="CodeQL" /></a>
  <a href="https://codecov.io/gh/blueprint-platform/openapi-generics"><img src="https://codecov.io/gh/blueprint-platform/openapi-generics/branch/main/graph/badge.svg" alt="Codecov" /></a>
  <br />
  <a href="https://plugins.gradle.org/plugin/io.github.blueprint-platform.openapi-generics"><img src="https://img.shields.io/gradle-plugin-portal/v/io.github.blueprint-platform.openapi-generics?label=Gradle%20Plugin%20Portal" alt="Gradle Plugin Portal version" /></a>
  <a href="https://central.sonatype.com/artifact/io.github.blueprint-platform/openapi-generics-server-starter"><img src="https://img.shields.io/maven-central/v/io.github.blueprint-platform/openapi-generics-server-starter" alt="Maven Central" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow.svg" alt="License: MIT" /></a>
  <br />
  <a href="docs/compatibility.md"><img src="https://img.shields.io/badge/Java-17%2B-lightgrey?logo=openjdk" alt="Java: 17+" /></a>
  <a href="docs/compatibility.md"><img src="https://img.shields.io/badge/Spring%20Boot-3.5.x%20%E2%86%92%204.x-6DB33F?logo=springboot&amp;logoColor=white" alt="Spring Boot: 3.5.x → 4.x" /></a>
  <a href="docs/compatibility.md"><img src="https://img.shields.io/badge/OpenAPI%20Generator-7.x-blue?logo=openapiinitiative" alt="OpenAPI Generator: 7.x" /></a>
</p>

A generated client can match your JSON and still replace your shared Java response types.
**Keep your envelope and container contracts intact in generated Java clients.**
OpenAPI Generics carries their identity through OpenAPI metadata, then specializes OpenAPI Generator's
Java generation to bind concrete payloads back to those contracts.

[Quickstart](docs/first-client.md) · [Documentation](https://blueprint-platform.github.io/openapi-generics/) · [Releases](https://github.com/blueprint-platform/openapi-generics/releases)

<a id="the-transformation-in-30-seconds"></a>

## How Java response types reach the client

Your Spring MVC endpoint returns a shared Java contract:

```java
ResponseEntity<ServiceResponse<Page<CustomerDto>>> getCustomers() { ... }
```

The server starter projects the **envelope, container and payload identities into OpenAPI**.
The `java-generics-contract` generator reads that metadata and binds the concrete response back to
the shared Java types:

```java
public class ServiceResponsePageCustomerDto
    extends ServiceResponse<Page<CustomerDto>> {}
```

`ServiceResponse<T>` and `Page<T>` still own their fields and behavior. The generated subclass is a
**transport binding**, not a new application contract. Generation reads the spec; it needs no running producer.

<details>
<summary>Inspect the OpenAPI identity metadata</summary>

```yaml
# ServiceResponsePageCustomerDto schema
x-api-wrapper: true
x-api-wrapper-type: io.github.blueprintplatform.openapi.generics.contract.envelope.ServiceResponse
x-api-wrapper-datatype: PageCustomerDto
x-data-container: Page
x-data-container-type: io.github.blueprintplatform.openapi.generics.contract.paging.Page
x-data-item: CustomerDto
```

OpenAPI is the protocol between server projection and client reconstruction. These extensions carry
Java identity without making OpenAPI the contract authority. Other tooling can ignore them.

</details>

<a id="see-the-proof"></a>

## Compare generated Java models

![Stock Java generates a response model with PageCustomerDto and Meta fields. The platform generator emits a subclass of the shared ServiceResponse with Page of CustomerDto.](docs/images/proof/generic-binding-comparison.svg)

Excerpts from generated sources compiled with the **same spec and client options**, with optional DTO
reuse disabled. `CustomerDto` remains upstream-generated in both outputs; the binding preserves the
shared `ServiceResponse` and `Page` identities.

[Reproduce the generated-source comparison](docs/images/README.md#proof-verification)

## Start with your project

The [first-client quickstart](docs/first-client.md) generates and compiles a client with released
**1.3.0** artifacts. The adoption guides use the same release. Resolve platform artifacts from
Maven Central and Gradle plugin IDs from the Plugin Portal. The repository samples use local installs
and composite builds to test this checkout. Released artifacts work directly from the public repositories.

If you already have an OpenAPI document, start with [client setup](docs/adoption/client-side-adoption.md#before-you-start).
A hand-maintained or published spec can drive reconstruction when it carries the required
[wrapper metadata](docs/architecture/architecture.md#projection-protocol). Upstream handles ordinary
schemas unless configuration suppresses a model or maps it to a shared DTO.

### Project the contract from your service

Add `io.github.blueprint-platform:openapi-generics-server-starter:1.3.0` alongside your selected Springdoc
WebMVC dependency. Keep supported controller signatures unchanged; the built-in `ServiceResponse<T>`
needs no envelope configuration. [Server setup](docs/adoption/server-side-adoption.md)

### Generate the client with your build tool

| Maven | Gradle |
| --- | --- |
| Use the ready-made codegen parent or configure the generation lifecycle in your own POM hierarchy. | Apply the official OpenAPI Generator and platform plugins in the client library. |
| **[Maven setup →](docs/adoption/client-side-adoption.md#maven)** | **[Gradle setup →](docs/adoption/client-side-adoption.md#gradle)** |

Both builds use `java-generics-contract` to compile a Java client and package it in a JAR. Choose
the generator version, spec, library and packages in the client build. The consumer application
uses the JAR as a dependency and manages its own framework runtime.

## Follow a complete application

The [canonical Gradle stack](samples/gradle/customer-service/README.md) uses Spring Boot 4 and
Java 25 LTS. It contains a producer, a reusable Java client library and a consumer application.
Its acceptance tests start both servers and call the consumer over HTTP.

```text
Consumer controller → service
  → CustomerServiceClient
  → client-library adapter
  → generated RestClient → producer
```

The tests check that direct and paged responses deserialize into the shared Java types. They also
check error handling across both HTTP hops. Separate checks verify producer snapshot equality and
configuration-cache reuse after repeated clean builds.

The [Maven Boot 4 client library](samples/spring-boot-4/customer-service-client/README.md) maps generated
response DTOs to application types at the adapter boundary. Its MockWebServer tests exercise generated
client calls independently of the Gradle stack's two-application acceptance tests.
The [sample catalog](samples/README.md) includes setup instructions and focused checks for response
shapes, transport and multi-spec generation.

## What the platform owns

Java contracts own their fields and behavior. OpenAPI Generics projects and validates their identity
and reconstructs generic wrappers by extending OpenAPI Generator's `JavaClientCodegen`. Upstream
continues to generate ordinary DTOs, APIs, authentication and transport. The starter runs during
Springdoc document generation. Your application configures its HTTP library and runtime serialization.

<a id="choose-your-envelope-reuse-dtos-when-needed"></a>

## Envelope, DTO and container ownership

### Bring your own envelope (BYOE)

The producer selects the envelope. Use the platform's `ServiceResponse<T>` or keep your application's
`ApiResponse<T>` by configuring the producer.

```yaml
openapi-generics:
  envelope:
    type: com.example.contract.ApiResponse
```

The client reads envelope identity from the projected metadata; no duplicate client envelope setting
is needed. Supply that shared Java type on the client classpath.

### Bring your own contract (BYOC)

BYOC is separate, optional client-side DTO reuse. Map a schema name to an
existing Java type, and supply its dependency, instead of generating that model. It does not select
the envelope. Without BYOC, ordinary DTOs are still generated; map them at the adapter boundary when
application code needs its own types.

### Built-in and application containers

Built-in containers are `List<T>`, `Set<T>` and the platform's `Page<T>` (distinct from Spring Data's
`Page<T>`). Explicitly registered application containers use the same metadata-driven reconstruction.

## Compatibility and 1.3.0

| Surface | Supported line |
| --- | --- |
| Platform artifacts | Java 17 bytecode (Java 17+) |
| API projection | Spring MVC on Spring Boot 3.5.x and 4.x |
| Client generation | OpenAPI Generator 7.x with Maven or Gradle 9.x, subject to the Gradle-specific generator capability |

The current development references are OpenAPI Generator **7.29.0** for Maven and **7.28.0** for Gradle.
The Boot 4 samples use Springdoc **3.3.1**. Choose versions within the supported lines. See the
[compatibility reference](docs/compatibility.md) for the Gradle-specific capability boundary and
[contract scope](docs/compatibility.md#contract-scope) for supported shapes.

1.3.0 adds Gradle integration, stricter wrapper metadata validation and broader async and multi-spec verification.
[Upgrade guidance](docs/compatibility.md#upgrading-to-130) · [Changelog](CHANGELOG.md)

## Implementation and further reading

See [module ownership](docs/architecture/architecture.md#architecture-overview),
[wrapper template patching](docs/architecture/architecture.md#wrapper-template-patching) and
[design trade-offs](docs/architecture/rationale.md#trade-offs-and-deliberate-boundaries).

<details>
<summary>Implementation modules</summary>

| Module | Role |
| --- | --- |
| [contract](openapi-generics-contract/README.md) | Pure Java shared envelope, paging and metadata types |
| [server starter](openapi-generics-server-starter/README.md) | Spring MVC contract projection |
| [Java codegen](openapi-generics-java-codegen/README.md) | Shared Java reconstruction semantics and wrapper templates |
| [Maven parent](openapi-generics-java-codegen-parent/README.md) | Selected-toolchain coherence and Maven generation lifecycle |
| [Gradle plugin](openapi-generics-gradle-plugin/README.md) | Official-plugin integration and selected-task wiring |
| [platform bill of materials (BOM)](openapi-generics-platform-bom/README.md) | Optional contract and server starter version alignment planned for 1.4.0 |

</details>

[Maintainer’s BYOE application example](https://github.com/bsayli/licensing)

## Contributing and license

[Contributing](CONTRIBUTING.md) · [Issues](https://github.com/blueprint-platform/openapi-generics/issues) ·
[Discussions](https://github.com/blueprint-platform/openapi-generics/discussions)

Project code is licensed under [MIT](LICENSE). See the [third-party licenses](licenses/README.md) for the bundled wrappers and adapted template. **Barış Saylı** · [GitHub](https://github.com/bsayli)

Documentation measurement: this README and the docs home use Scarf page-view pixels, not library runtime telemetry. [Details](docs/index.md#documentation-measurement).

<!-- Scarf tracking pixel - README -->
<img referrerpolicy="no-referrer"
src="https://static.scarf.sh/a.png?x-pxid=c623cace-dbdd-4882-96c2-ade255cfad1b&page=README.md"
width="1" height="1" alt=""
style="display:none;" />
