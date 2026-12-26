---
layout: default
title: Home
nav_order: 1
description: "Adopt and verify contract-preserving Java client generation."
permalink: /
---

# OpenAPI Generics documentation

Use OpenAPI Generics to publish shared Java response contracts from a Spring MVC service and
reuse them in generated Java clients. See the [project README](https://github.com/blueprint-platform/openapi-generics/blob/main/README.md)
for the generated-source comparison.

This site follows `main` (**1.4.0-SNAPSHOT**). Public quickstart and adoption examples use
**1.3.0**. [Documentation at the 1.3.0 tag](https://github.com/blueprint-platform/openapi-generics/tree/v1.3.0/docs)

## What are you trying to do?

- [Generate your first client](first-client.md) from a bundled spec with Maven or Gradle.
- [Publish an OpenAPI document from a Spring MVC producer](adoption/server-side-adoption.md).
  See how to [keep your own envelope](adoption/server-side-adoption.md#choose-the-envelope) or
  [register a container](adoption/server-side-adoption.md#register-an-application-container).
- Build a client library from your own spec with [Maven](adoption/client-side-adoption.md#maven) or
  [Gradle](adoption/client-side-adoption.md#gradle). [Reuse existing DTOs](adoption/client-side-adoption.md#optional-reuse-existing-dtos-with-byoc)
  if the client already has a shared model.
- [Troubleshoot projection or client generation](adoption/troubleshooting.md).

## Follow a working application

- [Gradle Spring Boot 4 stack](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/gradle/customer-service/README.md)
  runs a producer and consumer connected through a reusable client library.
- [Maven Spring Boot 4 client library](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/spring-boot-4/customer-service-client/README.md)
  shows how an adapter maps generated response DTOs to shared types.
- The [sample catalog](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/README.md)
  covers the Boot 3.5 stack, other response shapes and focused verification builds.

## Verify or understand the implementation

| Question | Reference |
| --- | --- |
| Which versions and response shapes are supported? | [Compatibility and support](compatibility.md) |
| How does Java identity travel from Spring MVC to the generated client? | [Architecture and projection protocol](architecture/architecture.md) |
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
