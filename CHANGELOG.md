# Changelog

All notable changes to this project will be documented in this file.

This project follows a contract-first release discipline:

- MAJOR — contract reset
- MINOR — backward-compatible capability expansion
- PATCH — bug fixes, dependency alignment, documentation, and build/release hygiene

---

## [Unreleased]

Development target **1.4.0-SNAPSHOT**.

### Added

- Added [public Maven and Gradle quickstarts](quickstart/README.md) with bundled wrappers and the Spring Boot RestClient starter to generate and compile a first client without a global build-tool installation.
- Added same-name and different-name BYOC bindings to the [multi-spec Maven sample](samples/generation-coverage/multi-spec-maven-client/README.md), including how to map a schema used in both generic responses and ordinary generated DTOs.

### Changed

- The optional [platform BOM](openapi-generics-platform-bom/README.md) now aligns `openapi-generics-contract` and `openapi-generics-server-starter` to its release. If you relied on the BOM for `springdoc-openapi-starter-common`, declare the Springdoc version in your project or use the matching dependency from your Springdoc WebMVC starter.
- Updated the public Maven quickstart and Boot 4 sample Docker builds to Maven 3.10.3. The quickstart verifies the distribution checksum and retains Maven Wrapper 3.3.4.
- Updated the Gradle plugin, customer sample, and public quickstart wrappers to Gradle 9.9.4 with SHA-256 verification. The minimum tested Gradle version remains 9.0.0.
- Updated the Java codegen artifact's SLF4J API dependency to 2.0.20. The host build continues to supply the logging provider.
- Updated the Maven codegen parent's default OpenAPI Generator and Maven examples to 7.29.0. Gradle verifies and demonstrates 7.28.0. Consumers still select their generator version within the supported range.
- Updated the Boot 4 customer samples and public quickstart BOMs to Spring Boot 4.1.4 for Maven and 4.2.1 for Gradle. The Boot 4 customer producers use Springdoc 3.3.1 with Swagger Core 3 and Jackson 3. The Boot 3.5 reference uses Springdoc 2.10.3 with Swagger Core Jakarta 2 and Jackson 2.
- Moved the ServiceResponse, BYOE, transport and multi-spec coverage samples to the Spring Boot 4.2.1 and Jackson 3 profile. Use JDK 25 LTS for the Boot 4 application samples, coverage builds and both public quickstarts. The dedicated Boot 3.5 sample still targets Java 21. [Sample catalog](samples/README.md)
- Updated the Gradle integration's embedded Spotless library to 4.12.0 for generated-source normalization.
- `openapi-generics-java-codegen` drops its direct dependency on `openapi-generics-contract`. Generated clients still need the shared contract types they use. The Maven codegen parent supplies the platform contract. Gradle consumers declare it as an application dependency.
- Clarified [Maven and Gradle adoption](docs/adoption/client-side-adoption.md) for existing OpenAPI specs, generated DTOs, and shared Java contracts. Added guidance on dependency scopes and BOM ownership.
- Documented [the scope of automatic OpenAPI projection](docs/adoption/server-side-adoption.md#grouped-and-filtered-documents) and how to configure a Springdoc group when the application can supply its exact Java response types.
- Documented the Maven 3.9.6 minimum for the reference OpenAPI Generator Maven plugin 7.29.0.
- Updated the [Gradle customer sample](samples/gradle/customer-service/README.md) so the Boot application supplies and versions the Spring/Jackson runtime. Its client adapter continues to expose the shared Java contracts.
- Completed Javadoc across the published Java modules.
- Removed Google Analytics from the documentation site and stopped sending referrers with Scarf pixel requests.

### Fixed

- Fixed Gradle plugin Javadoc warnings for managed types and removed sample-owned deprecation warnings from the canonical Gradle customer stack's snapshot test and IDE model loading.
- Isolated the Maven parent's generated-source Spotless execution so a client's own Spotless configuration cannot redirect it to handwritten Java.
- Fixed the Maven codegen parent overriding consumer-selected Springdoc dependencies. If your project relied on the parent for a Springdoc version, declare that version in your project.
- Aligned Maven build plugin versions across the platform reactor and the codegen parent, and made template preparation fail if either required model patch is missing. Existing Maven projects retain their selected OpenAPI Generator version.
- Fixed the server starter retaining previously processed OpenAPI documents after cache eviction or with caching disabled. Reprocessing a document now validates it again after a failed projection.
- OpenAPI documents with no discovered generic responses can now omit component schemas. A required wrapper still fails projection with `OpenApiProjectionException` and the wrapper name when its schema is missing, including when the entire schema map is absent.
- BYOC mappings to differently named Java classes now generate the correct generic type in direct and container response wrappers. When the same schema also appears in ordinary API or model types, configure the matching upstream `schemaMappings` entry.
- Restored the startup warning when the server starter is present and Springdoc is missing.
- Restored Docker Compose builds for the Boot 3 and Boot 4 customer samples and fixed recursive delete calls in the Boot 3 consumer.
- Fixed the Boot 4 Maven sample's request error handler to use Jackson 3 exceptions and report unrecognized JSON fields in its 400 response.
- Packaged the project's MIT license in binary, sources, and Javadoc JARs. The Java codegen binary and sources JARs also include the Apache 2.0 license and attribution for the adapted RestClient documentation template. The codegen POM declares the combined distribution as `MIT AND Apache-2.0`.
- Maven clients inheriting the codegen parent now control their own deployment destination and published POM. Declare a deployment repository and opt into Flatten Maven Plugin in the client build if needed.

---

## [1.3.0] - 2026-11-15

### Minor release

OpenAPI Generics 1.3.0 expands the platform with first-class Gradle integration, stricter client-generation contract validation, normalized generated Java output, and broader build-time verification coverage.

This release introduces a dedicated Gradle plugin for contract-aware client generation, strengthens fail-fast validation of generic wrapper metadata, expands regression coverage for asynchronous Spring MVC response wrappers and multi-spec generation scenarios, and hardens compatibility across supported Gradle and OpenAPI Generator versions.

### Added

- Added first-class Gradle support through the new `openapi-generics-gradle-plugin`.
- Added signed Gradle plugin publication support for Maven Central and Gradle Plugin Portal.
- Added automatic code generator provisioning, template management, generated-source registration, and multi-task support for Gradle builds.
- Added generated Java source normalization for Gradle client generation.
- Added configuration-cache compatible Gradle integration and Gradle 9.x verification.
- Added fail-fast validation for generic wrapper metadata during client generation.
- Added dedicated exception types for invalid generic wrapper contracts.
- Added regression coverage for asynchronous Spring MVC response wrapper discovery and reconstruction.
- Added a canonical Gradle-first Spring Boot 4.1.2 / Java 25 customer stack: producer → committed OpenAPI snapshot → generated RestClient → consumer, with shared contracts using BYOC (Bring Your Own Contract) and real direct/paged HTTP deserialization. The client module supersedes the former standalone Gradle client sample.
- Added dedicated multi-spec Maven generation coverage validating multiple isolated generator executions within a single module.

### Changed

- Aligned Maven and Gradle coverage tooling on JaCoCo **0.8.16**.
- Aligned Maven/core and Maven sample OpenAPI Generator current references to **7.27.0**, matching the existing Gradle reference; consumer-selected Maven plugin, core, generator and upstream template extraction remain coherent.
- Aligned Spring Boot 3.5 reference surfaces to Springdoc **2.10.0** and Spring Boot 4 surfaces to **3.2.0**.
- Established OpenAPI Generator **7.25.0** as the minimum verified Gradle integration baseline.
- Promoted the Gradle plugin and canonical Gradle sample wrappers/current references to **9.9.1**; the minimum tested Gradle edge remains **9.0.0**.
- Updated sample projects to use Spring Boot dependency management for improved dependency alignment.
- Upgraded the Spring Boot 4 sample baseline from **4.1.0** to **4.1.2**.
- Normalized sample Java sources using the project formatting standard.
- Improved documentation describing unsupported custom OpenAPI component schema naming.
- Expanded sample documentation covering asynchronous response wrappers, Gradle integration, and generation coverage.

### Fixed

- Added RestClient-scoped wrapper model documentation showing shared generic Java bindings without links to suppressed/BYOC local model docs; ordinary model/enum documentation remains upstream-owned. API documentation snippets and generated test behavior are unchanged.

- Preserved consumer `templateDir` settings on non-selected ordinary generator tasks.
- Aligned generation, source registration and normalization with effective `sourceFolder` from JSON/YAML `configFile`, including option precedence and configuration-cache invalidation.

### Quality & Verification

- Verified standalone Maven and Gradle documentation examples through real generation and generated-source compilation using locally staged 1.3.0 artifacts.
- Added CI execution for Gradle plugin `check` and explicit `e2eTest`, plus canonical stack clean build/test and asserted configuration-cache reuse; Maven core → samples and spec drift checks remain in place.
- Expanded unit, functional, integration, and real-codegen end-to-end coverage for Gradle integration.
- Verified isolated multi-task Gradle generation and mixed-generator scenarios.
- Verified generated-source registration and configuration-cache compatibility.
- Verified generated Java normalization after real OpenAPI Generator execution.
- Verified canonical Gradle sample snapshot drift detection, automatic source registration, shared contract identity over real HTTP, and configuration-cache reuse with generation/compilation/tests re-executed after clean.
- Verified compatibility with Gradle **9.0.0** and **9.9.1**.
- Verified OpenAPI Generator Gradle integration with minimum API/capability baseline **7.25.0**, current reference **7.27.0**, and explicit **7.24.0** negative boundary. Production API dependencies remain `compileOnly`; consumers select the official generator version.
- Verified fail-fast validation of invalid generic wrapper metadata.
- Verified asynchronous Spring MVC wrapper discovery using `CompletionStage` and `DeferredResult`.
- Verified isolated multi-spec Maven generation within a single module.

### Compatibility

- Preserves 1.2.x Java runtime contracts. See the [1.3.0 upgrade guidance](docs/compatibility.md#upgrading-to-130).
- Java 17+
- Spring Boot 3.x / 4.x
- OpenAPI Generator 7.x
- Gradle integration minimum verified OpenAPI Generator API/capability baseline: **7.25.0**; current reference **7.27.0**. The **7.24.0** negative case applies only to this integration boundary, not platform-wide 7.x support.
- Gradle supported line: **9.x**; minimum tested edge **9.0.0**, current wrapper/reference **9.9.1**. Current references are not consumer requirements or support minimums; previous currents are not accumulated in a permanent matrix.
- Maven and Gradle based client generation

---

## [1.2.1] - 2026-08-08

### Patch release

OpenAPI Generics 1.2.1 simplifies contract-driven wrapper reconstruction by making the generated OpenAPI document the single source of truth for envelope identity.

This release removes redundant client-side envelope configuration, completes end-to-end validation for application-defined generic containers with the built-in `ServiceResponse<T>` envelope, introduces a dedicated server-side exception model, and expands platform verification across contract reconstruction, framework compatibility, and standard HTTP transport behavior without changing runtime behavior.

### Added

- Added the `x-api-wrapper-type` vendor extension to preserve the fully qualified Java envelope type in projected wrapper schemas.
- Added contract-driven envelope reconstruction in the Java code generator based on `x-api-wrapper-type`.
- Added end-to-end validation for application-defined generic containers used with the built-in `ServiceResponse<T>` envelope.
- Expanded sample coverage for producer → OpenAPI → generated client → consumer validation using application-owned generic containers.
- Added a dedicated `transport-coverage` sample for multipart upload, binary download, and form-urlencoded compatibility with the Java RestClient generator.
- Added a dedicated exception hierarchy for the `openapi-generics-server-starter` module covering configuration, descriptor validation, projection, and generated contract validation failures.

### Changed

- Removed the need for client-side `openapi-generics.envelope` configuration when using aligned 1.2.1 producer and codegen components.
- Unified envelope reconstruction with the existing contract-driven metadata model used for generic containers.
- Replaced generic server-starter failure exceptions with platform-specific exception types while preserving fail-fast behavior and diagnostic messages.
- Upgraded Spring Boot to **3.5.16**.
- Upgraded the Spring Boot 4 sample baseline from **4.0.7** to **4.1.0**.
- Upgraded Springdoc to **2.9.0** for the Spring Boot 3 platform line and **3.1.0** for Spring Boot 4 samples.
- Upgraded the Spring Boot 4 reference stack from Java **21** to Java **25 LTS**.
- Updated Spring Boot 4 sample Docker images to use Java 25 and the `jarmode=tools` layered extraction model required by Spring Boot 4.1.
- Updated configuration property validation to use container-element `@Valid` semantics across supported Spring Boot lines.
- Upgraded OpenAPI Generator to **7.24.0**.
- Updated codegen module and sample documentation to reflect the contract-driven envelope metadata model.

### Quality & Verification

- Added regression coverage for `x-api-wrapper-type` metadata generation and consumption.
- Added verification that generated clients reconstruct wrapper inheritance without client-side envelope configuration.
- Verified built-in `ServiceResponse<T>` and BYOE (Bring Your Own Envelope) envelope generation using the same metadata-driven reconstruction pipeline.
- Verified producer → OpenAPI → generated client → consumer flows after removing redundant client-side envelope configuration.
- Added regression coverage for server-starter exception categorization across configuration, descriptor validation, projection, and contract validation failures.
- Verified that server-starter failures preserve existing diagnostic messages and fail-fast behavior while exposing platform-specific exception types.
- Added transport regression coverage for `multipart/form-data`, `application/octet-stream`, and `application/x-www-form-urlencoded`.
- Verified that standard OpenAPI Generator Java RestClient transport behavior remains intact while generic JSON response reconstruction is enabled.
- Verified multipart file plus structured JSON part generation together with `ServiceResponse<T>` reconstruction.
- Verified binary download generation using the standard Spring `Resource` abstraction without wrapper interference.
- Verified form-urlencoded request generation together with generic response reconstruction.
- Verified the Spring Boot 4 integration stack on Spring Boot 4.1.0, Springdoc 3.1.0, and Java 25 LTS.
- Verified mixed Java baselines with Java 21 for Spring Boot 3 samples and Java 25 for Spring Boot 4 samples while published platform artifacts continue targeting Java 17+.

### Compatibility

- Fully backward compatible with all 1.2.0 runtime contracts.
- Producer and codegen components are expected to be upgraded together as part of the 1.2.1 release line.
- Java 17+
- Spring Boot 3.x / 4.x
- OpenAPI Generator 7.x
- Maven-based client generation

---

## [1.2.0] - 2026-06-27

### Minor release

OpenAPI Generics 1.2.0 extends the contract-first platform with application-defined generic containers, richer projection metadata, and deterministic generated-source hygiene.

This release generalizes the container infrastructure introduced in 1.1, allowing applications to contribute their own generic container contracts while preserving the same projection, metadata enrichment, and client reconstruction pipeline.

All 1.1.x contracts remain fully backward compatible.

### Added

- Added support for application-defined generic container contracts through configuration.
- Added startup validation for configured generic containers, including generic type and collection property verification.
- Added support for configurable container item properties, enabling custom contracts such as `Paging<T>` and `Window<T>`.
- Added `x-data-container-type` vendor extension to preserve the fully qualified Java container type during OpenAPI projection.
- Added container identity preservation throughout response introspection, projection, metadata enrichment, and client reconstruction.
- Added deterministic generated-source hygiene phase to the Java code generation pipeline.
- Added automated cleanup of duplicate and unused imports in generated Java sources.
- Added comprehensive validation for configured container discovery, projection metadata generation, and reconstruction behavior.

### Changed

- Generalized the container model to support both built-in and application-defined generic containers through a unified descriptor model.
- Unified built-in and configured containers under the same projection, metadata, and reconstruction pipeline.
- Improved projection metadata by preserving resolved Java container identity alongside semantic container information.
- Improved generated Java source quality through deterministic post-generation cleanup.
- Updated documentation, architecture diagrams, samples, and adoption guides to cover configurable generic containers and enriched projection metadata.

### Quality & Verification

- Added regression coverage for application-defined generic container registration and validation.
- Added verification for `x-data-container-type` generation across supported container types.
- Added unit and integration tests covering configurable container projection, metadata enrichment, and reconstruction.
- Added regression coverage for generated-source hygiene and deterministic code generation.
- Verified producer → OpenAPI → generated client → consumer flows for both built-in and configured generic container contracts.
- Verified full backward compatibility with all 1.1.x response contracts.

### Compatibility

- Fully backward compatible with all 1.1.x releases.
- Java 17+
- Spring Boot 3.x / 4.x
- OpenAPI Generator 7.x
- Maven-based client generation

---

## [1.1.0] - 2026-06-21

### Minor release

OpenAPI Generics 1.1.0 introduces container-aware contract reconstruction and deterministic OpenAPI snapshot validation.

This release expands the platform's supported contract model while preserving backward compatibility with all 1.0.x contracts.

### Added

- Introduced first-class generic container infrastructure across projection and client generation.
- Added container-aware metadata model for projection, OpenAPI enrichment, and code generation.
- Added support for:
    - `ServiceResponse<List<T>>`
    - `ServiceResponse<Set<T>>`
    - `ServiceResponse<Page<T>>`
- Added support for the same container model in BYOE envelopes:
    - `YourEnvelope<List<T>>`
    - `YourEnvelope<Set<T>>`
    - `YourEnvelope<Page<T>>`
- Added container-aware wrapper reconstruction in generated Java clients.
- Added configurable container registration support for client-side reconstruction.
- Added deterministic OpenAPI snapshot validation across sample projects.
- Added committed OpenAPI specification snapshots as validation artifacts.
- Added automated specification drift detection during CI validation.
- Added projection metadata assertions for generated OpenAPI documents.

### Changed

- Generalized container handling into a dedicated platform capability instead of container-specific implementations.
- Unified projection and reconstruction behavior through shared container metadata.
- Extended wrapper naming and reconstruction logic to support container-aware response types.
- Expanded type coverage samples to validate container-based response contracts.
- Updated documentation, adoption guides, architecture references, and compatibility documentation for the container model.

### Quality & Verification

- Added end-to-end validation for:
    - `ServiceResponse<T>`
    - `ServiceResponse<List<T>>`
    - `ServiceResponse<Set<T>>`
    - `ServiceResponse<Page<T>>`
- Added equivalent BYOE validation coverage.
- Added OpenAPI snapshot regression validation for Spring Boot 3 and Spring Boot 4 sample stacks.
- Added verification coverage for projection metadata generation, vendor extension consistency, wrapper reconstruction, runtime deserialization, and consumer integration.
- Verified producer → OpenAPI → generated client → consumer flows across all supported response shapes.

### Compatibility

- Fully backward compatible with all 1.0.x releases.
- Java 17+
- Spring Boot 3.x / 4.x
- OpenAPI Generator 7.x
- Maven-based client generation

---

## [1.0.3] - 2026-06-13

### Patch release

OpenAPI Generics 1.0.3 is a platform hardening and verification update for the 1.0.x GA line.

No contract changes.  
No public API behavior changes.  
No generated client structure changes.

Fully compatible with the 1.0.0, 1.0.1, and 1.0.2 GA contracts.

### Changed

- Added dedicated type coverage sample suites for canonical `ServiceResponse<T>` and custom BYOE response envelopes.
- Added focused validation scenarios covering generic wrapper reconstruction, projection correctness, and generated client behavior.
- Expanded sample documentation with dedicated type coverage guides and verification flows.
- Added missing BYOE OpenAPI specifications required for complete sample validation.
- Upgraded platform modules and samples to Spring Boot 3.5.15.
- Upgraded OpenAPI Generator alignment to 7.23.0.
- Upgraded Spring Boot 4 samples to Spring Boot 4.0.7.
- Simplified sample module metadata and improved sample build structure consistency.
- Added direct enum payload support documentation and clarified enum component requirements.

### Quality & Verification

- Enforced reusable OpenAPI component requirements for direct enum generic payloads through `@Schema(enumAsRef = true)` validation.
- Prevented unsupported inline enum payloads from producing generic wrapper reconstruction metadata.
- Fixed generator lifecycle handling by removing ignored models before upstream global model graph processing.
- Eliminated misleading null-model warnings caused by intentionally ignored schemas during client generation.
- Ensured deterministic OpenAPI Generator version alignment across plugin execution, runtime dependencies, and template extraction.
- Added regression coverage for enum payload discovery, ignored model processing, and generator version consistency.
- Verified Spring Boot 3 and Spring Boot 4 sample pipelines after framework upgrades.
- Verified Docker-based sample execution and end-to-end producer/client/consumer flows.
- Closed all known 1.0.x platform issues related to enum payload validation, ignored model processing, and generator version alignment.

### Compatibility

- Java 17+
- Spring Boot 3.x / 4.x
- OpenAPI Generator 7.x
- Maven-based client generation

---

## [1.0.2] - 2026-05-16

### Patch release

OpenAPI Generics 1.0.2 is a maintenance and quality update for the 1.0.x GA line.

No contract changes.  
No public API behavior changes.  
No generated client structure changes.

Fully compatible with the 1.0.0 and 1.0.1 GA contracts.

### Changed

- Reworked README and documentation site content for clearer problem-to-proof-to-adoption flow.
- Clarified server-side and client-side adoption guides.
- Documented that `openapi-generics-server-starter` runs only during Springdoc OpenAPI document generation.
- Clarified Bring Your Own Envelope (BYOE) and Bring Your Own Contract (BYOC) semantics and configuration.
- Clarified fallback behavior for reverting to standard OpenAPI Generator output.
- Improved sample documentation and run-and-verify instructions.
- Centralized version management and strengthened parent POM alignment.
- Added Spotless-based source formatting to the build.

### Quality & Verification

- Hardened external model registry validation for BYOC mappings, including invalid and empty fully qualified class name detection with diagnostic warnings.
- Added unit tests for invalid and edge-case external model configurations.
- Stabilized Spring Boot 3 and Spring Boot 4 sample pipelines.
- Improved Docker-based sample builds for self-contained local verification.
- Strengthened CI workflows for snapshot and local-install validation.

---

## [1.0.1] - 2026-05-01

### Patch release

OpenAPI Generics 1.0.1 is a maintenance and release-hygiene update for the 1.0.x GA line.

No contract changes.  
No public API behavior changes.  
No generated client structure changes.

Fully compatible with the 1.0.0 GA contract.

### Changed

- Refined Maven POM hygiene across platform modules.
- Kept the root aggregator lifecycle-safe while preserving shared plugin management.
- Clarified build ownership between the root aggregator, platform modules, and the codegen parent.
- Updated OpenAPI Generator alignment to 7.23.0.
- Upgraded Spring Boot baseline from 3.5.13 to 3.5.15 across platform modules and samples.
- Documented upstream template governance and fail-fast patch validation.
- Strengthened dependency alignment and explicitly controlled transitive versions where necessary.

### Quality & Verification

- Added JaCoCo and Codecov integration.
- Added unit and edge-case coverage for server-side projection and wrapper enrichment behavior.
- Verified Spring Boot 3 and Spring Boot 4 sample pipelines.

---

## [1.0.0] - 2026-04-18

### General Availability

OpenAPI Generics 1.0.0 marks the General Availability release of the contract-first generics platform.

### Highlights

- Contract-first architecture with Java as the source of truth.
- OpenAPI treated strictly as a projection layer.
- Generics-aware client generation.
- Bring Your Own Envelope (BYOE).
- Bring Your Own Contract (BYOC).
- Deterministic contract-to-spec-to-client pipeline.
- Spring Boot 3 and Spring Boot 4 sample coverage.

### Compatibility

- Java 17+
- Spring Boot 3.x / 4.x
- OpenAPI Generator 7.x
- Maven-based client generation