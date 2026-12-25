---
layout: default
title: Home
nav_order: 1
description: "Adopt and verify contract-preserving Java client generation."
permalink: /
---

# OpenAPI Generics documentation

Preserve Java envelope and container identity across
`ServiceResponse<Page<CustomerDto>> → OpenAPI metadata → generated wrapper extends shared contract`.
For the problem, concrete before/after and project overview, start with the [README](https://github.com/blueprint-platform/openapi-generics/blob/main/README.md).

Consumer examples target the public **1.3.0** release. This site is built from `main`, currently on
**1.4.0-SNAPSHOT**, and may include later documentation improvements. For the release snapshot use
[tagged 1.3.0 documentation](https://github.com/blueprint-platform/openapi-generics/tree/v1.3.0/docs).

## What are you trying to do?

| Task | Start here | Result |
| --- | --- | --- |
| Generate and compile your first client | [Quickstart](first-client.md) | One payload, public dependencies, Maven or Gradle |
| Publish generic contracts from a Spring MVC service | [Server adoption](adoption/server-side-adoption.md) | Springdoc output carries envelope, container and payload metadata |
| Keep an existing application-owned envelope | [Choose the envelope](adoption/server-side-adoption.md#choose-the-envelope) | BYOE (Bring Your Own Envelope) preserves ownership without duplicate client configuration |
| Generate from an existing OpenAPI document | [Client prerequisites](adoption/client-side-adoption.md#before-you-start) | Use the spec directly, with reconstruction for schemas carrying wrapper metadata |
| Generate a Maven client | [Maven setup](adoption/client-side-adoption.md#maven) | Build a Java client library with the codegen parent or your own POM hierarchy |
| Generate a Gradle client | [Gradle setup](adoption/client-side-adoption.md#gradle) | Build a Java client library with the official generator plugin |
| Reuse existing Java DTOs | [Optional BYOC (Bring Your Own Contract) mappings](adoption/client-side-adoption.md#optional-reuse-existing-dtos-with-byoc) | Existing DTOs satisfy selected schemas instead of duplicate generation |
| Use an application-defined container | [Container registration](adoption/server-side-adoption.md#register-an-application-container) | Explicit Java identity survives projection and reconstruction |
| Check tool versions or supported shapes | [Compatibility reference](compatibility.md) | Supported lines, current references and integration-specific edges |

## Follow a working application

The main Maven and Gradle application examples use Spring Boot 4 and Java 25 LTS.

- [Canonical Gradle Boot 4 stack](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/gradle/customer-service/README.md): consumer HTTP endpoint →
  application service → remote client → library adapter → generated RestClient → producer.
- [Maven Boot 4 client library](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/spring-boot-4/customer-service-client/README.md): generated code
  behind an adapter, consumed by a separate Boot application.
- [Sample catalog](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/README.md): dedicated Boot 3.5 compatibility stack, BYOE, type/container, transport and multi-spec verification.

Generated wrappers are transport bindings. Keep them and generated API/invoker classes behind the
[client library boundary](adoption/client-side-adoption.md#keep-generated-types-behind-the-client-boundary).
BYOC is optional; envelope/container preservation does not require sharing every DTO.

## Verify or understand the implementation

| Question | Reference |
| --- | --- |
| What metadata should the producer emit? | [Projection metadata and checks](adoption/server-side-adoption.md#check-the-projected-document) |
| What should a generated client preserve? | [Client verification](adoption/client-side-adoption.md#verify-the-result) |
| Which tests prove wiring, compilation or runtime interoperability? | [Verification layers](compatibility.md#verification-evidence) |
| Which modules own projection, reconstruction and build wiring? | [Module ownership](architecture/architecture.md#architecture-overview) |
| How is the upstream template patched and checked? | [Wrapper template patching](architecture/architecture.md#wrapper-template-patching) |
| Why preserve Java contract ownership, and where does that guarantee end? | [Design trade-offs and scope](architecture/rationale.md#trade-offs-and-deliberate-boundaries) |
| What changed in 1.3.0? | [Changelog](https://github.com/blueprint-platform/openapi-generics/blob/main/CHANGELOG.md) |

Release consumer examples use explicit platform versions and release repositories; the repository
samples also document their separate development bootstrap. See [consumer prerequisites](adoption/client-side-adoption.md#before-you-start).

[Source and issues](https://github.com/blueprint-platform/openapi-generics) ·
[Discussions](https://github.com/blueprint-platform/openapi-generics/discussions)

## Documentation measurement

The repository README and this home page use [Scarf page-view pixels](https://docs.scarf.sh/web-traffic/).
These cookie-free image requests reach Scarf, which uses IP addresses to look up company information.
The pixels do not send a referrer. The Java libraries and Gradle plugin contain no runtime telemetry.
Page views do not establish unique users or production adoption.

<!-- Scarf tracking pixel - Docs Home -->
<img referrerpolicy="no-referrer"
src="https://static.scarf.sh/a.png?x-pxid=6d755e89-9777-4da0-9e21-018c95a2755d&page=docs-home"
width="1" height="1" alt=""
style="display:none;" />
