---
layout: default
title: Compatibility & Support
nav_order: 4
---

# Compatibility & support reference

Find supported versions, the exact versions used for verification, and which dependencies your build owns.
For configuration, see the [server adoption guide](adoption/server-side-adoption.md) or
the [client adoption guide](adoption/client-side-adoption.md).

[Supported lines](#supported-lines) · [Current references](#current-references-and-integration-edges) ·
[Contract scope](#contract-scope) · [Verification](#verification-evidence)

## Supported lines

Published platform artifacts target Java 17 bytecode and support **Java 17+**. Choose a build JDK
and application runtime supported by your framework and tools. The sample targets and repository
verification JDKs are listed below.

<div class="compact-version-table" markdown="1">

| Projection surface | Spring Boot | Springdoc | Integration |
| --- | --- | --- | --- |
| Boot 3.5 | 3.5.x | 2.8.x–2.10.x | Spring MVC |
| Boot 4 | 4.x | 3.x | Spring MVC |

</div>

<div class="compact-version-table" markdown="1">

| Reconstruction surface | OpenAPI Generator | Build line |
| --- | --- | --- |
| Maven | **7.x** | Maven integration |
| Gradle | **7.x**, subject to the integration capability edge below | **9.x** |

</div>

Support covers documented platform-owned behavior within these lines. Representative tests/samples
maintain that support; not every patch combination has a separate test stack. Absence from the
reference table does not make a version unsupported.

## Current references and integration edges

**Current/reference** means the repository's exact verification/default input, not a consumer requirement
or support minimum. **Minimum edge** and **negative boundary** describe a specific integration.

### Server and sample versions

<div class="compact-version-table" markdown="1">

| Server reference | Sample Java target | Spring Boot | Springdoc |
| --- | --- | --- | --- |
| Dedicated Boot 3.5 compatibility stack | 21 | 3.5.16 | **2.10.3** |
| Boot 4 Maven stack | 25 | 4.1.4 | **3.3.1** |
| Boot 4 canonical Gradle stack | 25 | 4.2.1 | **3.3.1** |
| Maven type and transport coverage | 25 | 4.2.1 | **3.3.1** |

</div>

The Boot 4 examples use Java 25 LTS. The [public quickstarts](first-client.md) use the BOMs from
their corresponding customer stacks and Jackson 3 for RestClient. Their wrappers use Maven 3.10.3
or Gradle 9.9.4. Both use platform 1.4.0, with the upstream generator versions from the table below.

The Boot 4 producers use Springdoc 3.3.1 with Swagger Core 3.0.0 and Jackson 3. The dedicated
Boot 3.5 stack uses Springdoc 2.10.3,
Swagger Core Jakarta 2.2.56 and Jackson 2.

### Build and generator versions

The Maven core and Gradle plugin checks run on JDK 21. The full Maven samples build runs on JDK 25,
including the dedicated Boot 3.5 sample, which compiles for Java 21. The model-only Gradle E2E
exercises Java reconstruction and compilation with Jakarta annotations.

| Tool surface | Supported line | Minimum edge | Current/reference | Negative boundary |
| --- | --- | --- | --- | --- |
| Maven/core OpenAPI Generator (OAG) | 7.x | No additional platform-wide numeric minimum declared here | **7.29.0** | No platform-wide numeric rejection declared here |
| Gradle OAG integration | 7.x with required capability | **7.25.0** API/verified capability baseline | **7.29.0** verification runtime | **7.24.0**, this integration only |
| Gradle distribution | 9.x | **9.0.0** minimum tested distribution | **9.9.4** wrapper/reference | No additional negative point declared here |

The reference OpenAPI Generator Maven plugin 7.29.0 requires Maven 3.9.6 or newer. Check the
Maven requirement of the plugin version you select.

Gradle supports Java 25 for the daemon and toolchains starting with 9.1.0. The repository verifies
the 9.0.0 integration edge on JDK 21. [Gradle 9.1.0 release notes](https://docs.gradle.org/9.1.0/release-notes.html)

The Gradle integration requires resolvable, non-consumable `openApiGeneratorExtra`; it is a capability
boundary, not a platform-wide numeric version gate. Production official API dependencies remain
`compileOnly` at the minimum OAG API baseline; test runtime selection is independent. Gradle API
compilation follows the build distribution, not a separate minimum-distribution compile target.

When an upstream candidate passes verification, it replaces the previous entry in the current reference
table. Historical references belong in release notes and verification records. Keep the minimum and
negative cases tied to the underlying capability. The Gradle OpenAPI Generator edge applies only to
that integration. The general OpenAPI Generator 7.x support line still applies to Maven.

## Version ownership and build coherence

| Surface | Consumer chooses | Platform maintains |
| --- | --- | --- |
| Maven | `openapi-generator.version`, spec, library, packages and normal options | One selected version across official Maven plugin, core, generator and upstream `Java/model.mustache` extraction |
| Gradle | Applies/versions official `org.openapi.generator`; selects tasks and normal options | `withPlugin` integration, templates from the running official classloader, matching platform codegen and selected-task wiring |
| Framework/runtime | Boot, Springdoc, serialization and client-library stack within support policy | Projection/reconstruction interoperability within the documented scope |

In 1.4.0, the [optional platform BOM](adoption/server-side-adoption.md#optional-align-platform-dependencies)
aligns the contract and server starter to its release. Select the Maven codegen parent or Gradle
plugin separately at the same release. Consumers continue to choose their own Boot, Springdoc and
OpenAPI Generator versions within the supported policy.

## Upgrading to 1.4.0

Align the OpenAPI Generics components used by the producer and client library at **1.4.0**.
Review [BOM and Springdoc version ownership](#upgrading-the-platform-bom) if an older BOM or
codegen parent supplied your Springdoc version. If the client library previously obtained the
shared contract through the codegen artifact, declare `openapi-generics-contract` directly or
inherit the Maven codegen parent. See the [1.4.0 changelog](https://github.com/blueprint-platform/openapi-generics/blob/v1.4.0/CHANGELOG.md#140)
for the Maven toolchain and client publication changes.

## Upgrading the platform BOM

When adopting 1.4.0, review your Springdoc and platform dependency management. If an older
`openapi-generics-platform-bom` or Maven codegen parent supplied a version for
`springdoc-openapi-starter-common`, declare the Springdoc version in your dependency management or
on the dependency. If you use a Springdoc WebMVC starter, select the starter version for your Boot
line and let it supply the matching `common` dependency. The 1.4.0 BOM also manages
`openapi-generics-server-starter`. Review existing starter and contract overrides when upgrading
so the two resolve to the intended platform release.

## Upgrading to 1.3.0

When upgrading to 1.3.0, move all OpenAPI Generics components you use to the **1.3.0 release line**
together. This includes the producer's `openapi-generics-server-starter`, the shared
`openapi-generics-contract`, and the components for your client build. For Maven, align
`openapi-generics-java-codegen-parent` and `openapi-generics-java-codegen`. For Gradle, upgrade
`openapi-generics-gradle-plugin`, which provisions the matching codegen version.
Spring Boot, Springdoc and the official OpenAPI Generator versions remain consumer choices within
the supported lines and integration boundaries above.

Existing 1.2.x Java runtime contracts can be kept as-is when upgrading the platform components.

Contract backward compatibility is separate from security maintenance. Preserving 1.2.x contracts does
not promise security backports to 1.2.x binaries; see the [security maintenance table](https://github.com/blueprint-platform/openapi-generics/blob/main/SECURITY.md#supported-versions).

## Contract scope

| Supported capability | Boundary |
| --- | --- |
| Built-in envelope | Pure Java shared `ServiceResponse<T>` |
| BYOE (Bring Your Own Envelope) envelope ownership | Concrete application class, one generic parameter, one direct payload field of that parameter's type; no record/multi-parameter/nested payload-slot envelope |
| Built-in containers | `List<T>`, `Set<T>`, shared platform `Page<T>` |
| Registered application containers | Concrete class/record, one type parameter, declared `List<T>`/`Set<T>` item property using it directly; shared type available to the client |
| Optional BYOC (Bring Your Own Contract) reuse | Client schema-name → external Java contract mappings; dependency supplied separately; does not identify the envelope |
| MVC wrapper discovery | Supported synchronous and async wrappers; no arbitrary generic-graph inference |

Java contracts are authoritative; OpenAPI is their projection and the producer/client protocol.
Generated wrappers are concrete transport/deserialization bindings. Keep generated API/invoker and
wrapper classes behind a client adapter rather than making them application contracts.

Projection is scoped to Spring MVC. WebFlux and other server frameworks are outside that scope.
Automatic projection targets the unfiltered default Springdoc document. See the
[grouped and filtered document guidance](adoption/server-side-adoption.md#grouped-and-filtered-documents).
The shape boundaries exclude arbitrary nested generic graphs, unregistered container inference,
and projected component names that differ from resolved Java simple names (including custom
`@Schema(name = "...")`). The separately configured BYOC class name can differ from the schema
name in 1.4.0. Client reconstruction targets Java. See
[server shape requirements](adoption/server-side-adoption.md#supported-response-shapes) and
[design trade-offs](architecture/rationale.md#trade-offs-and-deliberate-boundaries).

## Ownership boundary

| OpenAPI Generics owns | Surrounding ecosystem/application owns |
| --- | --- |
| Generic projection protocol and envelope/container identity | Ordinary OAG API/model/authentication/transport generation |
| Metadata validation and contract-aware Java reconstruction, including BYOE/BYOC | HTTP library internals and serialization customization |
| Reconstruction template preparation, required patch-drift detection and generated-source hygiene | Framework configuration, runtime/library choice and application architecture |

Interoperability tests exercise surrounding behavior without transferring its ownership to the platform.
OpenAPI tooling that does not understand these vendor extensions can still consume the document.

## Verification evidence

| Layer | Establishes | Does not establish |
| --- | --- | --- |
| Unit/context tests | Deterministic contract, projection, metadata and codegen component behavior | Every framework/tool patch combination |
| Fixture-based Gradle TestKit | Plugin classpath, task/source wiring, templates and configuration-cache integration | Real codegen or HTTP interoperability |
| Real-codegen E2E / Maven generation samples | Generated-source compilation, suppression/reuse and affected cache paths | Runtime HTTP interoperability for every shape |
| Application/runtime tests | Specific exercised HTTP/deserialization paths; canonical Gradle tests call consumer endpoints through to the producer | Exhaustive type/transport combinations |
| Committed spec drift checks | Reviewed projection stability against snapshots | Runtime client correctness by themselves |

[Samples](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/README.md) separate type/container, multi-spec and transport checks; ordinary Java
RestClient multipart/binary/form scenarios remain upstream-owned. Build/test definitions and executed
results determine coverage; a test file's existence alone does not prove execution.
