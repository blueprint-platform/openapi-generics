---
layout: default
title: Troubleshooting
parent: Adoption Guides
nav_order: 3
---

# Troubleshoot a generation build

Keep the failing command, platform/official generator versions, selected library/options and the
smallest relevant spec/build fragment. Remove credentials before sharing logs. Report an issue with
that reproduction when the checks below do not explain the failure.

| Symptom | Check | Corrective action |
| --- | --- | --- |
| Gradle cannot find the platform plugin | Plugin ID/version and `pluginManagement.repositories` | Resolve plugin IDs through `gradlePluginPortal()`; project `mavenCentral()` alone does not configure plugin discovery. Apply the official OpenAPI Generator plugin explicitly too. |
| Codegen/contract cannot resolve | Project repositories and matching platform versions | Use Maven Central for the released platform dependencies. Do not copy repository-only `includeBuild` or `mavenLocal()` bootstrap into a public consumer. |
| Java release 25 is unavailable | Maven's runtime JDK or Gradle's selected Java toolchain | Use JDK 25 for the public quickstarts and Boot 4 samples. In your own build, select the Java release and a build JDK that support your framework and tools. |
| `OpenApiGenericsCodegenVersionConflictException` | A direct codegen dependency differs from the plugin manifest version | Remove the independent declaration; the plugin provisions its matching codegen. Align platform components. |
| `OpenApiGeneratorCompatibilityException` | The running official plugin lacks the required `openApiGeneratorExtra` capability | Check the [integration edge](../compatibility.md#current-references-and-integration-edges); it is not a platform-wide OAG exclusion. |
| Expected a shared wrapper but got an ordinary Java model | The response schema referenced by the operation | Check for `x-api-wrapper: true` and the [complete metadata](server-side-adoption.md#check-the-projected-document) in the generator input. Schemas without wrapper metadata use ordinary Java model generation. |
| An ordinary API or model references a DTO suppressed by BYOC | The upstream schema mapping for that DTO | Configure the same Java type through OpenAPI Generator's `schemaMappings`. See [reuse existing DTOs with BYOC](client-side-adoption.md#optional-reuse-existing-dtos-with-byoc). |
| Grouped OpenAPI is missing wrapper metadata, or a filtered document fails with `Missing wrapper schema` | Which generic handlers Springdoc included and which response types the starter discovered | Use the unfiltered default document for automatic projection. For an explicitly configured group, verify that the supplied Java response types match the handlers included in the document. See [grouped and filtered documents](server-side-adoption.md#grouped-and-filtered-documents). |
| A BYOC wrapper uses the schema name when the Java class has a different name | The platform codegen version | With 1.3.0, use a shared type with the same simple name. Wrapper aliases are part of the 1.4.0 development version. |
| Wrapper metadata is rejected | Wrapper/envelope identity and the container name/type/item triple in the actual input spec | Correct the producer projection or spec; follow [metadata checks](server-side-adoption.md#check-the-projected-document). Do not infer identity from generated names. |
| `TemplatePreparationException` or required patch-anchor drift | Running official generator version and full diagnostic | Check the [wrapper template source and required anchors](../architecture/architecture.md#wrapper-template-patching), keep the supported version selection coherent, and report the minimal reproduction. |
| Shared Java envelope/container/DTO type cannot compile | Compile classpath and optional BYOC mapping | Add the actual shared contract dependency. A mapping supplies identity, not the Java classes. |
| Spring/Jackson classes cannot compile | Selected generator library and Boot/Jackson option/dependency profile | Use one coherent [client dependency set](client-side-adoption.md#add-the-client-dependencies); Boot/Jackson choices are consumer-owned. |
| Generated files exist but are not compiled | Maven source registration or Gradle selected task and effective source folder | Use the [Maven lifecycle](client-side-adoption.md#maven), or Java plugin plus `java-generics-contract` tasks in Gradle. Check JSON/YAML `configFile` and option precedence before adding manual roots. |

[Quickstart](../first-client.md) · [Client adoption](client-side-adoption.md) ·
[Server adoption](server-side-adoption.md)
