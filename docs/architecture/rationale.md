---
layout: default
title: Rationale
parent: Understand
nav_order: 2
---

# Architectural rationale: why preserve Java contract identity?

<a id="table-of-contents"></a>

## Decision in brief

Use Java as the authority for shared envelopes and containers. Publish their identities alongside
concrete response schemas, then use that metadata to generate Java subclasses of the shared types.
A client library can expose `ServiceResponse<Page<CustomerDto>>` while keeping the generated subclass
inside the library. [Architecture and projection protocol](architecture.md)

<a id="the-enduring-problem"></a>
<a id="the-semantic-gap-language-type-systems-vs-structural-schemas"></a>

## Why the response schema alone is insufficient

In Java, `ServiceResponse<Page<CustomerDto>>` names an envelope and a container and supplies their
type arguments. A concrete OpenAPI schema can describe the same JSON fields without recording which
Java classes own them. For example, an array of customers describes the wire shape of both a Java
`List<CustomerDto>` and a `Set<CustomerDto>`. A Java client that needs to reuse those types also needs
to know their identities. [Java Language Specification on parameterized types](https://docs.oracle.com/javase/specs/jls/se17/html/jls-4.html#jls-4.5)

<a id="theoretical-capabilities-in-openapi-31-and-json-schema-2020-12"></a>
<a id="current-state-of-the-tooling-ecosystem"></a>
<a id="distinguishing-specification-implementation-and-ecosystem-constraints"></a>

OpenAPI 3.1 Schema Objects use JSON Schema Draft 2020-12. `$ref` and composition reuse or combine
schema constraints. `$dynamicRef` and `$dynamicAnchor` also let a reusable schema resolve references
according to the evaluation context. These keywords define schema evaluation. Java superclass and
type-argument selection still require a mapping understood by the generator.
[OpenAPI Schema Object](https://spec.openapis.org/oas/v3.1.1.html#schema-object) ·
[JSON Schema reference semantics](https://json-schema.org/draft/2020-12/json-schema-core#ref)

The [generated-source comparison](../images/README.md#proof-verification) shows the practical
consequence. With the same input and client options, upstream `java` generates a model with the
response fields. `java-generics-contract` generates a subclass of the shared envelope with the
concrete page and payload types.

<a id="core-architectural-decision"></a>
<a id="position-within-the-broader-openapi-ecosystem"></a>

## Carry Java identity in OpenAPI

The producer projects Java contracts to OpenAPI and records the selected envelope, container and
payload in `x-` extensions. The generator validates the metadata and uses it to emit a concrete
binding. The client build supplies the shared classes as dependencies. Tools that ignore the
extensions can still use the ordinary response schemas. A team that maintains its OpenAPI document
by hand can provide the same metadata for its shared Java responses.
[OpenAPI Specification Extensions](https://spec.openapis.org/oas/v3.1.1.html#specification-extensions)

Bring Your Own Envelope (BYOE) lets the producer select an application-owned envelope. Bring Your
Own Contract (BYOC) lets the client reuse selected DTOs. Envelope and container identity can be
preserved while ordinary DTO generation continues through upstream OpenAPI Generator.
[Producer setup](../adoption/server-side-adoption.md#choose-the-envelope) ·
[Client DTO reuse](../adoption/client-side-adoption.md#optional-reuse-existing-dtos-with-byoc)

<a id="why-waiting-for-upstream-is-often-insufficient-for-production-systems"></a>
<a id="why-common-workarounds-are-often-insufficient-at-scale"></a>

## Alternatives

| Approach | When it fits | Cost when shared Java types matter |
| --- | --- | --- |
| Use stock generation and map at the client boundary | The client only needs the wire fields, or few responses need shared types | The adapter maps independently generated response classes into the shared contract |
| Maintain concrete responses or handwritten client bindings | A small API has a few response types that are easy to keep in sync | Each binding needs review when the shared contract or wire shape changes |
| Customize templates or post-process generated code | A team needs full control over the generated Java | The team owns the customization and must give it a reliable source of Java identity |
| Keep OpenAPI authoritative | The schema drives clients in several languages | Reusing an existing Java type hierarchy still calls for Java-specific mappings |

The project uses the upstream generator's extension points and a wrapper-specific template overlay.
The same reconstruction code serves Maven and Gradle. [OpenAPI Generator customization](https://openapi-generator.tech/docs/customization/) ·
[Wrapper template patching](architecture.md#wrapper-template-patching)

## Trade-offs and deliberate boundaries

- The producer and generator share a metadata protocol. A spec transformation between the two needs
  to carry the extensions forward for responses that rely on reconstruction.
- Generated Java depends on the shared artifact versions selected by the client. Check generated
  compilation and HTTP deserialization when you change a shared contract.
- The integration depends on upstream generator hooks and template anchors. Required anchor drift
  fails the build, and new upstream references need verification.
- Projection covers Spring MVC. Reconstruction covers documented Java envelope and container shapes.
  The application retains runtime serialization, and upstream OpenAPI Generator owns ordinary client
  generation. [Compatibility and contract scope](../compatibility.md#contract-scope)

<a id="when-this-approach-is-appropriate"></a>
<a id="when-this-approach-is-not-appropriate"></a>
<a id="conclusion"></a>

## When to use it

Use this approach when Java producers and client libraries share a response hierarchy and generated
clients need to preserve it. Stock generation is a good fit when wire compatibility meets the
client's needs, or when most clients use other languages. The value of sharing the Java types
should justify publishing and maintaining the metadata and shared dependencies.

<a id="project-documentation"></a>
<a id="specifications"></a>
<a id="related-projects"></a>

## References

- [Architecture](architecture.md) and [compatibility](../compatibility.md) for implementation and support.
- [Springdoc](https://springdoc.org/) for Spring application projection and [OpenAPI Generator Java options](https://openapi-generator.tech/docs/generators/java/) for client generation.
