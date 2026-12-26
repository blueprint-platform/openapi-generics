---
layout: default
title: Rationale
parent: Understand
nav_order: 2
---

# Architectural rationale: why preserve Java contract identity?

<a id="table-of-contents"></a>

[Java types and schemas](#why-the-response-schema-alone-is-insufficient) ·
[Toolchain constraints](#what-the-toolchain-must-preserve) ·
[Design decision](#carry-java-identity-in-openapi) ·
[Alternatives](#alternatives) · [Trade-offs](#trade-offs-and-deliberate-boundaries)

## Decision in brief

Use Java as the authority for shared envelopes and containers. Publish their identities alongside
concrete response schemas, then use that metadata to generate Java subclasses of the shared types.
A client library can expose `ServiceResponse<Page<CustomerDto>>` while keeping the generated subclass
inside the library. This preserves the types that application code depends on at the cost of maintaining
an explicit metadata protocol and verifying its integration with Springdoc and OpenAPI Generator.

<a id="the-enduring-problem"></a>
<a id="the-semantic-gap-language-type-systems-vs-structural-schemas"></a>

## Why the response schema alone is insufficient

A generic envelope gives successful responses a shared metadata structure while letting each operation
choose its payload. A container can itself be shared, as with `Page<T>`.

```java
ResponseEntity<ServiceResponse<Page<CustomerDto>>> getCustomers(...)
ResponseEntity<ApiResponse<List<OrderDto>>> getOrders(...)
```

The Java compiler knows both the named types and their arguments. The envelope can evolve separately
from individual payloads while retaining its place in the Java type hierarchy. OpenAPI describes the
wire structure. An array schema, for example, can describe the JSON for either `List<CustomerDto>`
or `Set<CustomerDto>`. A generator needs the Java identity to choose which shared type to use.
[Java Language Specification on parameterized types](https://docs.oracle.com/javase/specs/jls/se17/html/jls-4.html#jls-4.5)

The [generated-source comparison](../images/README.md#proof-verification) illustrates the difference.
With the same input and client options, upstream `java` generates a response class with its own
fields. `java-generics-contract` generates a subclass of the shared envelope with the concrete page
and payload types. Across services, separate response classes add mapping work and can drift from the
contract that the application owns.

<a id="theoretical-capabilities-in-openapi-31-and-json-schema-2020-12"></a>

## What OpenAPI and JSON Schema can express

OpenAPI 3.1 Schema Objects use JSON Schema Draft 2020-12. `$ref` and composition reuse or combine schema
constraints. With `$dynamicRef` and `$dynamicAnchor`, a generic-like container schema can resolve a
reference differently when evaluated within a schema that supplies a concrete binding. These keywords
control schema evaluation. Generating a Java subclass still requires the generator to map that
relationship to a particular shared superclass and its type arguments.
[OpenAPI 3.1 Schema Object](https://spec.openapis.org/oas/v3.1.1.html#schema-object) ·
[JSON Schema reference semantics](https://json-schema.org/draft/2020-12/json-schema-core#ref)

<a id="current-state-of-the-tooling-ecosystem"></a>
<a id="distinguishing-specification-implementation-and-ecosystem-constraints"></a>

## What the toolchain must preserve

- **Specification.** OpenAPI and JSON Schema define how schemas describe and validate the response.
  Java class identity comes from a mapping that the generator understands.
- **Implementation.** Springdoc must project the concrete response. A parser or transformation must
  carry its identity through the document. The Java generator must use that identity to bind the
  response to the shared type hierarchy.
- **Integration.** All three stages have to agree on envelope, container and item identity. Support
  for a schema keyword in one tool establishes only that tool's behavior.

The maintained samples exercise the explicit metadata path with the selected Springdoc and OpenAPI
Generator versions. That evidence covers those builds. The [compatibility reference](../compatibility.md#verification-evidence)
describes what the projection, compilation and runtime checks establish.

<a id="why-waiting-for-upstream-is-often-insufficient-for-production-systems"></a>

### Why the project uses an explicit protocol

Framework integrations, parsers and language generators ship independently. A coordinated solution
needs to reach the full toolchain before a team can rely on it for SDK delivery, contract tests or
service upgrades. An explicit metadata path gives mixed code-first and spec-first teams a way to
adopt Java reconstruction in stages. Reproducible inputs and checked output support diffs, tests and
upgrades while upstream tooling evolves.

<a id="core-architectural-decision"></a>
<a id="position-within-the-broader-openapi-ecosystem"></a>

## Carry Java identity in OpenAPI

1. The producer projects concrete response schemas and records the envelope, container and payload
   identities in `x-` extensions.
2. The client generator validates that metadata and emits a thin binding that extends the shared Java
   type. The client build supplies those shared classes as dependencies.

The OpenAPI document connects the two phases. Tools that ignore the extensions can still use the
ordinary response schemas. You can enable projection while keeping your current client generator, or
adopt reconstruction using a hand-maintained spec with the required metadata.
[Projection and reconstruction diagram](architecture.md#architecture-overview) ·
[OpenAPI Specification Extensions](https://spec.openapis.org/oas/v3.1.1.html#specification-extensions)

Bring Your Own Envelope (BYOE) lets the producer select an application-owned envelope. Bring Your Own
Contract (BYOC) lets the client reuse selected DTOs. The generator can bind the shared envelope and
container while upstream continues to generate ordinary DTOs.
[Producer setup](../adoption/server-side-adoption.md#choose-the-envelope) ·
[Client DTO reuse](../adoption/client-side-adoption.md#optional-reuse-existing-dtos-with-byoc)

<a id="why-common-workarounds-are-often-insufficient-at-scale"></a>

## Alternatives

| Approach | When it fits | Cost when shared Java types matter |
| --- | --- | --- |
| Use stock generation and map at the client boundary | The client only needs the wire fields, or few responses need shared types | The adapter maps independently generated response classes into the shared contract. |
| Maintain concrete responses or handwritten bindings | A small API has few response types | Copies of envelope fields need review whenever the shared contract changes. A generated subclass inherits those fields from the shared class. |
| Customize generator templates | A team needs control over generated Java | A template needs preserved server-side identity, and broader overrides require more review during upgrades. |
| Rewrite generated sources after generation | An existing pipeline already controls and checks those rewrites | Ad hoc changes to type relationships obscure ownership and can make regeneration inconsistent. |
| Keep OpenAPI authoritative | The schema drives clients in several languages | A shared Java hierarchy still requires a generator mapping. Hand-maintained schema copies can drift if Java also claims authority. |

OpenAPI Generics extends upstream `JavaClientCodegen` and uses a small wrapper overlay shared by Maven
and Gradle. It verifies both template dispatch anchors with the selected upstream toolchain. The
observed history includes `oneOf` and record dispatch changes that preserved those anchors. RestClient
wrapper model documentation uses a similarly narrow overlay. Ordinary model documentation, API examples
and generated tests stay with their existing upstream templates.
[Verified upstream dispatch history](architecture.md#upstream-dispatch-history) ·
[OpenAPI Generator customization](https://openapi-generator.tech/docs/customization/)

The build also normalizes generated Java and removes unused imports. Those formatting actions leave
contract reconstruction to the generator.

## Trade-offs and deliberate boundaries

- The producer and generator share a metadata protocol. Spec transforms must carry the extensions
  for responses that rely on reconstruction.
- The producer discovers supported signatures and uses explicit configuration for application-owned
  envelopes and registered containers. The client selects the generator and supplies the shared
  dependencies. This keeps reconstruction deterministic for the documented shapes.
- The integration depends on upstream hooks and template anchors. Required anchor drift fails the
  build, and new upstream references need verification.
- Generated Java depends on the shared artifact versions selected by the client. Check generated
  compilation and HTTP deserialization when changing a shared contract. Applications depend on the
  shared types and keep transport bindings behind the adapter.
- Projection covers Spring MVC. Reconstruction covers the documented Java envelope and container
  shapes. Applications own runtime serialization, and upstream OpenAPI Generator owns ordinary
  client generation. See the [supported contract scope](../compatibility.md#contract-scope).

<a id="when-this-approach-is-appropriate"></a>

## When to use it

Use this approach when producers and Java client libraries share a response hierarchy across services
or teams, and duplication, mapping or drift has become a measurable cost. A shared contract module
provides one owner for those types. Springdoc can publish the metadata from Java, and spec-first teams
can publish equivalent metadata for their shared contracts. The value of reproducible generation and
shared types should justify maintaining the protocol and dependencies.

<a id="when-this-approach-is-not-appropriate"></a>
<a id="conclusion"></a>

Stock generation is a good fit when only the wire shape matters, responses have little in common,
or most consumers use other languages. Teams that use OpenAPI as the authority can choose Java-specific
mappings for the places that need them. Revisit the choice if the selected parser and generator can
preserve the needed identities throughout the pipeline or if the cost of maintaining the metadata
outweighs the benefit.

## References

### Project documentation

- [Architecture](architecture.md) and [compatibility](../compatibility.md)
- [Server adoption](../adoption/server-side-adoption.md) and [client adoption](../adoption/client-side-adoption.md)

### Specifications

- [OpenAPI 3.1.0](https://spec.openapis.org/oas/v3.1.0.html) and [OpenAPI 3.2.0](https://spec.openapis.org/oas/v3.2.0.html)
- [JSON Schema Draft 2020-12](https://json-schema.org/draft/2020-12)

### Related projects

- [OpenAPI Generator](https://github.com/OpenAPITools/openapi-generator) and its [Java generator options](https://openapi-generator.tech/docs/generators/java/)
- [Swagger Parser](https://github.com/swagger-api/swagger-parser)
- [springdoc-openapi](https://github.com/springdoc/springdoc-openapi)
