# Repository operating contract

OpenAPI Generics preserves Java response envelope and container identity across Spring MVC projection
and generated Java client reconstruction. Extend the product for concrete contract-preservation needs
or demonstrated integration defects. Require a current use case before adding integrations, abstractions
or sample variants.

Use the [architecture](docs/architecture/architecture.md) for design, [compatibility](docs/compatibility.md)
for support policy, the [adoption guides](docs/adoption/index.md) for consumer setup, and
[CONTRIBUTING.md](CONTRIBUTING.md#testing) for verification commands.

## Git workflow

- Use `main` by default for work authorized by a maintainer.
- Create a branch or pull request only when the user explicitly requests it.
- When the user requests a commit and push, verify the changes, commit on `main`, and push directly
  to `origin/main`.
- If branch protection, remote divergence, or another blocker prevents a direct push, report the
  blocker. Do not create an alternative branch or pull request on your own.
- Do not force-push, run destructive resets, or take actions that would discard user changes.
- Follow the separate authorization requirements for [release and publication](#release-and-publication).

## Contract authority and module boundaries

- **Java contracts are authoritative.** Keep `openapi-generics-contract` pure Java. It owns the
  platform types such as `ServiceResponse<T>` and `Page<T>`. Applications own their envelopes,
  registered containers and shared DTOs. Keep Spring, Springdoc and other runtime frameworks out of
  the contract module.
- OpenAPI is the protocol between server projection and client reconstruction. Generated wrappers are
  transport bindings for concrete generic parameters and deserialization. The shared Java definitions
  remain authoritative. Reuse external Java models where the architecture requires it and suppress
  generation of those models.

| Module | Ownership boundary |
|---|---|
| `openapi-generics-server-starter` | Spring MVC projection; keep `OpenApiPipelineOrchestrator` idempotent |
| `openapi-generics-java-codegen` | Shared `java-generics-contract` reconstruction semantics and template overlay. Resolve envelope/container identities from metadata without a direct dependency on the platform contract artifact. Generated clients still need the shared types they use. |
| `openapi-generics-java-codegen-parent` | Maven generation lifecycle and selected-toolchain coherence |
| `openapi-generics-gradle-plugin` | Official Gradle plugin integration; independent of the Maven reactor |
| `openapi-generics-platform-bom` | Optional same-release alignment for the contract and server starter |

`java-generics-contract` extends upstream `JavaClientCodegen`. Keep reconstruction semantics in the shared
generator and Maven and Gradle lifecycles independent. Ordinary model, API, authentication and transport
behavior remains upstream-owned. RestClient is the canonical sample choice. Add library-specific examples
or checks when a concrete contract-preservation or interoperability regression warrants them.

## Compatibility and version ownership

Consumers choose framework and tool versions within the supported policy. The platform keeps the
integration coherent with the consumer-selected toolchain.

- Keep supported lines, current references, minimum edges and negative cases distinct. Consult
  [compatibility](docs/compatibility.md) for declared support and build configuration and executable tests
  for exact values. Sample pins, compile baselines and wrappers are surface-specific.
  A current reference is a verification input or default, independent of the support minimum.
- Verify stable upstream candidates against the official release notes or registry metadata. Check
  runtime and build-tool prerequisites before testing them on the existing implementation. Replace
  the previous reference with a passing candidate and investigate concrete failures. Change a
  compatibility edge only when the underlying API or capability boundary changes. The Gradle
  integration's OpenAPI Generator edge applies to that integration. A line can remain supported
  without a dedicated reference stack.

### Maven coherence

Declare shared plugin versions in the owning parent’s `pluginManagement` using its version
properties. Use the owning BOM or `dependencyManagement` for coordinated dependencies. Check the
effective POM when changing inheritance, scopes or overrides, and keep independent examples self-contained.

The consumer-selected `openapi-generator.version` stays aligned across the official Maven plugin, `openapi-generator-core`, `openapi-generator`, and upstream `Java/model.mustache` extraction. The platform BOM does not manage these versions or pin consumer runtimes.

`openapi.generics.skip=true` skips Maven extraction/patching/overlay/normalization. It does not change `generatorName`; stock generation also requires choosing upstream `java`. It is not a Gradle opt-out API.

### Gradle ownership and lifecycle

- Integrate through `withPlugin("org.openapi.generator", ...)`; never implicitly apply, replace, or override the official plugin/version. Generator name, spec, library, packages and ordinary options remain consumer-owned.
- Discover upstream templates from the running official plugin classloader, not a second independently resolved upstream runtime in consumer repositories. Missing/ambiguous template ownership and required template patch-anchor drift fail explicitly.
- Provision only the platform-version-aligned `openapi-generics-java-codegen` artifact; conflicting direct codegen declarations fail.
- Production official API dependencies remain `compileOnly` at the minimum OAG API baseline. Functional/E2E runtime selection is independent. This is distinct from the minimum tested Gradle distribution edge; Gradle API compilation follows the build distribution, and the wrapper is a reference, not a support minimum.
- `openApiGeneratorExtra` is a resolvable, non-consumable capability boundary, not a platform-wide numeric version gate.
- Apply templates, classpath wiring, preparation dependencies, source registration and normalization only to `GenerateTask` instances selecting `java-generics-contract`, including custom/multiple tasks. Custom tasks do not inherit the default task's worker classpath. Preserve non-selected tasks, especially consumer `templateDir` settings; an absent provider assigned with `set` can erase them.
- With the Java plugin, register roots and compilation dependencies from each selected task's output and effective `sourceFolder`, including upstream `configFile` binding/option precedence. Generation, registration and normalization must use the same root; consumers must not need manual source-set or compile dependency workarounds.
- Keep providers lazy/configuration-cache safe. Install project-level Java/source-set wiring outside `GenerateTask.configureEach` mutation scope. Track config-file contents; avoid output-provider dependencies that create task cycles.
- Capture normalization state during configuration; do not access Project/task extensions during execution. Normalize as the generation task's final action, before output snapshots. Consumers do not need the Spotless Gradle plugin.

## Client libraries and samples

- The API producer publishes the OpenAPI specification. The client library build generates and packages the Java client. Consuming applications use the resulting library as a regular dependency. The Maven codegen parent and Gradle plugin govern the client library build lifecycle.
- Canonical adapters expose stable Java contracts and contain generated transport details. Export shared types used in public signatures (Maven compile scope or Gradle `api`). Canonical Boot applications supply their framework runtime and version management. Adapters compile against it with Maven `provided` or Gradle `compileOnly`, using local BOM constraints as needed. Declare adapter-owned runtime dependencies where the adapter configures them, such as Apache HttpClient in the Maven samples.
- If a Gradle library exposes generated signatures with application-supplied framework types, use `compileOnlyApi` for those types and ensure the downstream compile classpath can resolve versions. Match BOM scope to the classpath that needs the constraints. See the [dependency ownership guide](docs/adoption/client-side-adoption.md#gradle-dependency-exposure-and-runtime-ownership).
- [Application stacks and focused harnesses](samples/README.md) serve different purposes. Application stacks show adoption boundaries. Harnesses isolate shape, generation or HTTP interoperability and may use generated types directly. The [public quickstart](quickstart/README.md) verifies first-client generation and compilation with released artifacts and public repositories.

## Projection protocol and supported shapes

BYOE selects an application-owned envelope on the producer (`openapi-generics.envelope.type`). The
producer emits `x-api-wrapper-type`. Derive client envelope imports and types from that metadata, with
the envelope configured once on the producer.
BYOC maps schema names to external Java DTOs through generator `additionalProperties`
(`openapi-generics.response-contract.<Model>=<FQCN>`), independently of the envelope.

| Projection extension | Meaning |
| --- | --- |
| `x-api-wrapper` | Boolean wrapper marker |
| `x-api-wrapper-type` | Fully qualified Java envelope identity |
| `x-api-wrapper-datatype` | Payload type |
| `x-data-container` | Semantic or simple container name |
| `x-data-container-type` | Fully qualified container identity |
| `x-data-item` | Item type |
| `x-ignore-model` | Retain the schema and suppress duplicate Java model generation |

Validate wrapper metadata before reconstruction. Container name, type and item travel together.
Derive `x-envelope-import`, `x-envelope-type` and `x-extra-imports` within codegen from the canonical
[projection protocol](docs/architecture/architecture.md#projection-protocol). Apply `x-ignore-model`
only to schemas whose Java generation should be suppressed. Required transport wrappers must be emitted.

- Container semantics are metadata-driven, not Page-specific branching. Built-ins are `List<T>`, `Set<T>`, and `Page<T>`. Explicit application containers require a concrete class/record with one type parameter and a declared `List<T>`/`Set<T>` item property using it directly; their shared Java type must be on the client classpath.
- BYOE requires a concrete class with one generic parameter and one direct payload field of that parameter's type. Record envelopes, multiple generic parameters and nested generic payload slots are unsupported; supply containers as the envelope's type argument at usage sites.
- Runtime projection supports Spring MVC synchronous and supported async wrappers. WebFlux, arbitrary generic graph reconstruction, non-Java reconstruction and runtime client-side reflection are out of scope.

## Failure semantics and evidence

- Fail explicitly for invalid platform-owned invariants (envelope/container/metadata inconsistency, reconstruction errors, required template drift), using existing module exceptions or `IllegalStateException` as appropriate. Do not add hidden fallback behavior or runtime type guessing.
- Preserve intentional `Optional.empty`, warn-and-skip and no-op outcomes. A general fail-fast preference is not a reason to harden/rewrite them without a concrete requirement or defect.
- Use implementation, build configuration and executed checks as primary evidence. Keep docs and
  the changelog consistent with that evidence. Resolve stale documentation against verified behavior.
  Use observed results to report which tests ran and what they covered.
- Verify at the affected layer. Unit tests establish deterministic component behavior; fixture-based TestKit tests establish integration wiring, not real codegen. Real-codegen E2E establishes generation/compilation/cache behavior; it does not imply runtime HTTP interoperability. Use application runtime tests for that claim.
- Generated/build outputs are not source authority and are not committed by default. Committed sample OpenAPI snapshots are deliberate validation artifacts: review intentional updates and make drift visible in verification/CI.

Use the [CI workflows](.github/workflows) for execution details. Preserve core-before-samples ordering and
committed spec drift checks. Run Gradle real-codegen E2E explicitly against freshly staged artifacts
in its isolated repository. Canonical Gradle stack verification requires two clean builds with build
cache disabled and an explicit configuration-cache reuse assertion. Keep public quickstart resolution
isolated from reactor artifacts. Report the tested revision, commands and observed results. Record
local verification and remote workflow results separately.

Before calling a change complete, review the entire diff against the requested outcome and the
applicable module conventions. Check correctness, maintainability, affected callers, lifecycle
ordering, effective dependency scopes and packaging where relevant. Remove redundant configuration
and unrelated changes. Resolve findings or report remaining limitations even when tests pass.

## Release and publication

- Write [Unreleased notes](CHANGELOG.md#unreleased) for developers evaluating, adopting or upgrading
  the product. State the affected surface, user impact and any required action. Record internal CI,
  test and publication details in the development plan or Git history.
- Treat published versions, tags and artifacts as immutable. Obtain explicit authorization for
  production uploads, publication and release tagging. An upload pending manual approval is still an upload.
- Keep credentials, signing secrets and raw credential-bearing invocation data out of logs, Git and
  provenance. Preserve verification evidence for the exact candidate, including source identity,
  artifact hashes/signatures and channel consistency. Keep candidate-specific procedures and status
  in the release execution record.
