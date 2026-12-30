---
layout: default
title: Home
nav_order: 1
description: "Adopt and verify contract-preserving Java client generation."
permalink: /
---

# OpenAPI Generics documentation

Use OpenAPI Generics to publish shared Java response contracts from a Spring MVC service and
reuse them in generated Java clients. The projected response carries the envelope and container
identities that the generator needs to bind the shared Java types.

<div class="contract-flow">
  <ol aria-label="Response contract flow" role="list">
    <li>
      <strong>Spring MVC</strong>
      <code>ServiceResponse&lt;<wbr>Page&lt;CustomerDto&gt;&gt;</code>
      <svg class="contract-flow-arrow" viewBox="0 0 16 16" aria-hidden="true" focusable="false">
        <path d="M2.5 8h10m-4-4 4 4-4 4" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" />
      </svg>
    </li>
    <li>
      <strong>OpenAPI</strong>
      <span>Envelope and container metadata</span>
      <svg class="contract-flow-arrow" viewBox="0 0 16 16" aria-hidden="true" focusable="false">
        <path d="M2.5 8h10m-4-4 4 4-4 4" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" />
      </svg>
    </li>
    <li>
      <strong>Generated Java Client</strong>
      <code>ServiceResponsePageCustomerDto<br>extends ServiceResponse&lt;<wbr>Page&lt;CustomerDto&gt;&gt;</code>
    </li>
  </ol>
</div>

[Compare generated Java models](https://github.com/blueprint-platform/openapi-generics/blob/main/README.md#compare-generated-java-models)

The public quickstart and adoption examples use released **1.4.0** artifacts.
[Source tag](https://github.com/blueprint-platform/openapi-generics/tree/v1.4.0) ·
[Changelog](https://github.com/blueprint-platform/openapi-generics/blob/v1.4.0/CHANGELOG.md#140) ·
[Maven Central](https://central.sonatype.com/artifact/io.github.blueprint-platform/openapi-generics/1.4.0) ·
[Gradle Plugin Portal](https://plugins.gradle.org/plugin/io.github.blueprint-platform.openapi-generics/1.4.0)

## What are you trying to do?

| Task | Start here | Result |
| --- | --- | --- |
| Generate your first client | **[Quickstart](first-client.md)** | Compile a Java client from a bundled spec with Maven or Gradle. |
| Publish a Spring MVC API | [Server adoption](adoption/server-side-adoption.md) | Add Java envelope and container identity to the Springdoc output. |
| Start with an existing OpenAPI document | [Client prerequisites](adoption/client-side-adoption.md#before-you-start) | Identify the metadata and dependencies the client library needs. |
| Build a Maven client library | [Maven setup](adoption/client-side-adoption.md#maven) | Configure generation with the codegen parent or your own POM hierarchy. |
| Build a Gradle client library | [Gradle setup](adoption/client-side-adoption.md#gradle) | Configure generation with the official OpenAPI Generator plugin and the platform plugin. |
| Keep your own envelope | [BYOE configuration](adoption/server-side-adoption.md#choose-the-envelope) | Select the application-owned envelope on the producer. |
| Reuse existing Java DTOs | [Optional BYOC mappings](adoption/client-side-adoption.md#optional-reuse-existing-dtos-with-byoc) | Map selected schemas to shared Java classes in the client build. |
| Use an application-defined container | [Register a container](adoption/server-side-adoption.md#register-an-application-container) | Carry the shared container type through projection and reconstruction. |
| Diagnose a projection or build failure | [Troubleshooting](adoption/troubleshooting.md) | Resolve common projection, generation and compilation problems. |

## Follow a working application

| Example | What it shows |
| --- | --- |
| [Gradle Spring Boot 4 stack](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/gradle/customer-service/README.md) | Follow a consumer HTTP request through the client library to the producer. |
| [Maven Spring Boot 4 client library](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/spring-boot-4/customer-service-client/README.md) | See how an adapter maps generated response DTOs to shared Java types. |
| [Sample catalog](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/README.md) | Find the Boot 3.5 stack and focused examples for response shapes, transport and multi-spec generation. |

## Verify or understand the implementation

| Question | Reference |
| --- | --- |
| Which versions and response shapes are supported? | [Compatibility and support](compatibility.md) |
| How does Java identity travel from Spring MVC to the generated client? | [Architecture](architecture/architecture.md) · [Projection protocol](architecture/architecture.md#projection-protocol) |
| How do I check the projected spec and generated client? | [Producer checks](adoption/server-side-adoption.md#check-the-projected-document) · [Client checks](adoption/client-side-adoption.md#verify-the-result) |
| What do the different verification layers cover? | [Verification evidence](compatibility.md#verification-evidence) |
| How is the upstream model template patched and checked? | [Wrapper template patching](architecture/architecture.md#wrapper-template-patching) · [Upstream dispatch history](architecture/architecture.md#upstream-dispatch-history) |
| When is preserving Java contract identity worth the extra metadata? | [Design rationale](architecture/rationale.md) |
| What changed in each release? | [Changelog](https://github.com/blueprint-platform/openapi-generics/blob/main/CHANGELOG.md) |

[GitHub repository](https://github.com/blueprint-platform/openapi-generics) ·
[Report a bug](https://github.com/blueprint-platform/openapi-generics/issues) ·
[Start a discussion](https://github.com/blueprint-platform/openapi-generics/discussions)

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
