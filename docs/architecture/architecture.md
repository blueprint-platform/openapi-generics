---
layout: default
title: Architecture
parent: Understand
nav_order: 1
---

# Architecture: preserve ownership across a projection boundary

The producer projects Java response contracts to OpenAPI. The generator uses the document to bind
concrete payloads to the shared Java types, for example
`ServiceResponsePageCustomerDto extends ServiceResponse<Page<CustomerDto>>`. The generated subclass
binds the response for transport and deserialization. The shared classes still own fields and behavior.

Use [adoption](../adoption/index.md) for configuration and [rationale](rationale.md) for the design
trade-offs. This page explains how the implementation separates authority, protocol and lifecycle.

## Architecture overview

![Java contracts project through OpenAPI metadata into generated transport bindings; a client adapter exposes the application boundary.](../images/architecture/openapi-generics-architecture.svg)

[Open the full-size diagram](../images/architecture/openapi-generics-architecture.svg) ·
[Diagram sources](../images/README.md)

The diagram covers the projection and build phases. At runtime, the consumer calls the producer
through the client library. For the HTTP sequence, see the
[Gradle customer stack](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/gradle/customer-service/README.md#http-request-path).

The OpenAPI document connects independently executed projection and reconstruction phases. Springdoc
discovers controller signatures during projection. The generator reads the saved spec and can run with
the producer offline. The metadata identifies the types, and the client adds them to its compile and
runtime classpaths through Java dependencies.

| Authority / integration | Owns | Does not own |
| --- | --- | --- |
| Platform `contract` | Built-in ServiceResponse, Page, metadata and error-extension Java types | Spring/runtime integration or every application's DTO/envelope |
| Application contracts | BYOE (Bring Your Own Envelope) envelope, optional shared DTOs and registered containers in that domain | Generated transport implementation |
| Server starter | MVC discovery, supported shape resolution, projection and metadata validation | Request handling or runtime serialization |
| Java codegen | Shared reconstruction semantics, filtering/import resolution and small template overlays | Ordinary upstream API/model/authentication/transport behavior |
| Maven parent / Gradle plugin | Their own template/classpath/source/normalization lifecycles | Reimplementing reconstruction semantics or choosing consumer upstream versions |

## Projection protocol

A page wrapper schema carries:

```yaml
x-api-wrapper: true
x-api-wrapper-type: io.github.blueprintplatform.openapi.generics.contract.envelope.ServiceResponse
x-api-wrapper-datatype: PageCustomerDto
x-data-container: Page
x-data-container-type: io.github.blueprintplatform.openapi.generics.contract.paging.Page
x-data-item: CustomerDto
```

| Extension | Meaning |
| --- | --- |
| `x-api-wrapper` | Boolean wrapper marker |
| `x-api-wrapper-type` | Fully qualified Java envelope identity |
| `x-api-wrapper-datatype` | Projected payload datatype |
| `x-data-container` | Container semantic/simple name used by the binding |
| `x-data-container-type` | Shared container fully qualified Java class name |
| `x-data-item` | Concrete container item type |
| `x-ignore-model` | Retain a schema while suppressing duplicate Java model generation |

Use `x-ignore-model` on schemas that should stay in OpenAPI without a generated Java class, such as
projected infrastructure with a shared implementation. Keep it off wrappers the generator must emit.
Supply container name, type and item together for `List`, `Set`, `Page` and registered containers.
All four use the same metadata-driven reconstruction path.

The client derives `x-envelope-import`, `x-envelope-type` and `x-extra-imports` internally. They are not
producer requirements or alternative envelope selectors. Other OpenAPI tooling can ignore the vendor
extensions; equivalent metadata can be supplied in an externally maintained spec without transferring
Java contract ownership to that spec.

## Projection internals

`OpenApiGenericsAutoConfiguration` connects Springdoc customization to
`OpenApiPipelineOrchestrator`. Discovery uses MVC handler mappings, then introspection and policy
resolution determine the supported envelope/payload/container descriptors. Schema processing enriches
concrete wrappers, marks duplicate infrastructure for exclusion and runs the contract guard.

The orchestrator can enrich and validate the same document again without changing a valid projection.
Springdoc owns document creation and caching. The starter runs during OpenAPI publication.

Envelope/container descriptors are explicit boundaries:

- **BYOE** selects a concrete application class with one generic parameter and one direct field of
  that parameter's type. Usage sites bind containers as the parameter; the envelope itself does not
  define a nested generic payload slot. Envelope identity is selected once on the producer.
- Built-in List/Set arrays and platform Page preserve their distinct Java identities. A Set cannot be
  reconstructed from array shape alone; semantic metadata matters.
- An application container is explicitly registered as a concrete class/record with one type parameter
  and a declared List/Set item property using it directly. Its Java type must also reach the client.
- Supported MVC wrappers are unwrapped before generic projection. Async server signatures therefore
  reuse the same response schema/binding as their synchronous equivalents; they do not create a new
  client-side async contract shape.

[Server adoption](../adoption/server-side-adoption.md) owns practical examples and validation requirements.

## Reconstruction internals

`GenericAwareJavaCodegen` specializes upstream `JavaClientCodegen` through normal hooks:

1. `processOpts` initializes the optional external-model registry.
2. `fromModel` records schemas suppressed by protocol metadata or BYOC (Bring Your Own Contract).
3. `postProcessModels` filters ignored entries, validates wrapper metadata and resolves external payload
   imports plus envelope identity.
4. `postProcessAllModels` removes ignored entries from the global graph, delegates upstream processing
   and cleans dangling ignored model imports.
5. Upstream templates continue generating ordinary models/APIs/supporting files; the platform wrapper
   partial renders the shared generic superclass for marked wrappers.

**BYOC is optional DTO reuse**, expressed by client schema-name → fully qualified Java class name mappings. It neither selects the
envelope nor means every ordinary model must be shared. Without a mapping, DTO generation stays
upstream-owned. The external Java dependency is still the consumer's responsibility.

The generated wrapper has concrete generic parameters for transport/deserialization. A reusable client
library configures the generated API/invoker and exposes a stable adapter API; controllers/services
should consume that API and shared contracts, mapping ordinary generated DTOs where their application
boundary requires it. Focused codegen harnesses may inspect generated types directly as test subjects.

<a id="template-ownership-and-documentation"></a>

## Wrapper template patching

Upstream `Java/model.mustache` dispatches ordinary enum, oneOf, POJO and record models where the
selected version supports them. Integrations discover or extract that resource, add a dispatch branch
for marked wrappers and apply the shared codegen overlay. The build fails if a required anchor changes
or template ownership cannot be established.

### Upstream dispatch history

The patch uses two anchors around the upstream model dispatch.

| OpenAPI Generator | Dispatch evidence |
| --- | --- |
| [3.0.0](https://github.com/OpenAPITools/openapi-generator/blob/v3.0.0/modules/openapi-generator/src/main/resources/Java/model.mustache) | The template already has the outer `models → model → isEnum` structure. |
| [5.0.0](https://github.com/OpenAPITools/openapi-generator/blob/v5.0.0/modules/openapi-generator/src/main/resources/Java/model.mustache) | Upstream adds `oneOf` dispatch and keeps the outer structure. |
| 7.20.0, 7.23.0, 7.24.0, 7.25.0, 7.26.0, 7.27.0, 7.28.0 | The dispatch block is byte-identical in these checked artifacts. |
| 7.29.0 | Upstream adds a record branch to ordinary model dispatch and preserves both wrapper patch anchors. |

Maven fails the build if either required patch is missing. Gradle checks both anchors and establishes
template ownership from the running official plugin before applying the overlay.

### RestClient model documentation

The RestClient-specific **model documentation** overlay dispatches only marked wrapper docs to a small
partial that reuses the Java wrapper fragment. It shows generic/shared identities without links to
suppressed/reused local model docs. Ordinary RestClient model/enum docs delegate to upstream partials;
other libraries retain their documentation templates. API documentation snippets and generated test
scaffolding remain upstream-owned. Doc display does not modify model graph, producer metadata or Java
binding semantics.

## Build integrations: same semantics, different lifecycles

| Concern | Maven parent | Gradle plugin |
| --- | --- | --- |
| Official tool/version | Consumer `openapi-generator.version` aligns official plugin/core/generator | Consumer applies/versions official plugin; platform integrates via `withPlugin` |
| Upstream template origin | Extract from the selected OpenAPI Generator (OAG) artifact | Discover from the running official plugin classloader; no independently resolved upstream template runtime |
| Platform codegen | Same platform release as parent | Same platform release as plugin manifest; conflicting direct declarations fail |
| Selection | Consumer generator execution configuration | Only `GenerateTask` instances selecting `java-generics-contract`, including custom/multiple tasks |
| Sources / compilation | Default build-helper root plus official execution source registration | Java plugin registers each selected task's effective output/sourceFolder and compilation dependency |
| Normalization | Parent `process-sources` hygiene over configured includes | Selected generation task's final action, before output snapshots |

Maven custom outputs need a separate check that normalization includes cover them; compilation alone
does not prove this. Gradle default/custom tasks do not inherit one another's worker classpath, so
selected-task wiring is explicit. Non-selected tasks retain consumer template settings; setting an
absent provider can erase those settings and is intentionally avoided.

Gradle source registration is installed outside `GenerateTask.configureEach` mutation scope. Effective
`sourceFolder` follows upstream config binding and option precedence (`configOptions`, task
`additionalProperties`, config-file values, default). Config-file contents are tracked; source root
providers avoid output dependencies that would introduce task cycles. Execution actions capture state
during configuration and do not look up Project/task extensions at execution time. These choices
support configuration-cache replay; they are not a general Isolated Projects or cache-relocation guarantee.

The optional platform BOM on the 1.4.0 development line aligns the contract and server starter.
The server starter owns its Springdoc compile and test reference. Consumers choose their frameworks and build tools
within the current, minimum and negative references described in [compatibility](../compatibility.md).

## Validation and evidence

Invalid envelope or container configuration, inconsistent wrapper metadata, reconstruction errors and
drift in required template anchors fail at the layer that owns them. Unsupported or unresolved
introspection can return `Optional.empty`. Invalid optional BYOC registrations can log a warning and
be skipped, and normalization can skip missing directories. Verify the projected document to confirm
it includes every intended contract.

| Evidence | What it establishes |
| --- | --- |
| Unit and context tests | Descriptor, metadata, model filtering, import and orchestration behavior. |
| Fixture-based TestKit | Gradle source and classpath wiring and configuration-cache behavior with fixtures. |
| Real code generation and compilation | The selected templates run, bindings compile, and the exercised Gradle cache paths work. |
| Application HTTP tests | Deserialization and interoperability on the HTTP paths those tests call. |
| Committed spec checks | Projection stability against a reviewed snapshot and visible drift when output changes. |

The [Gradle acceptance tests](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/gradle/customer-service/README.md#build-and-acceptance-verification)
call the real consumer endpoint through its controller, service, remote client and adapter to the
producer. The type and transport harnesses exercise their own documented runtime paths. Upstream
generation and the application's HTTP stack still handle multipart, binary and form serialization.
See [verification evidence](../compatibility.md#verification-evidence) for the checks at each layer.

<a id="scope-and-navigation"></a>

## Supported scope and modules

Published platform code targets Java 17 bytecode. Projection uses Spring MVC, reconstruction targets
Java, and Maven and Gradle provide build integrations. Arbitrary nested generic graphs, unregistered
container inference, WebFlux and custom component names differing from Java simple names are outside
supported scope. See [compatibility](../compatibility.md) for platform support and example build inputs.

- [Java contract module](https://github.com/blueprint-platform/openapi-generics/blob/main/openapi-generics-contract/README.md)
- [Server starter](https://github.com/blueprint-platform/openapi-generics/blob/main/openapi-generics-server-starter/README.md)
- [Shared codegen](https://github.com/blueprint-platform/openapi-generics/blob/main/openapi-generics-java-codegen/README.md)
- [Maven parent](https://github.com/blueprint-platform/openapi-generics/blob/main/openapi-generics-java-codegen-parent/README.md)
- [Gradle plugin](https://github.com/blueprint-platform/openapi-generics/blob/main/openapi-generics-gradle-plugin/README.md)
- [Platform BOM](https://github.com/blueprint-platform/openapi-generics/blob/main/openapi-generics-platform-bom/README.md)
