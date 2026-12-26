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

[Plugin, dependencies and JDK](#plugin-dependencies-and-jdk) ·
[Response wrappers and shared types](#response-wrappers-and-shared-types) ·
[Templates and generated sources](#templates-and-generated-sources)

## Plugin, dependencies and JDK

### Gradle cannot find the platform plugin

Check the plugin ID, version and `pluginManagement.repositories`.

Resolve plugin IDs through `gradlePluginPortal()`. Project `mavenCentral()` alone does not configure
plugin discovery. Apply the official OpenAPI Generator plugin explicitly too.

### Codegen/contract cannot resolve

Check project repositories and matching platform versions.

Use Maven Central for the released platform dependencies. Do not copy repository-only `includeBuild` or `mavenLocal()` bootstrap into a public consumer.

### Java release 25 is unavailable

Check Maven's runtime JDK or Gradle's selected Java toolchain.

Use JDK 25 for the public quickstarts and Boot 4 samples. In your own build, select the Java release and a build JDK that support your framework and tools.

### Conflicting codegen version

**Diagnostic** `OpenApiGenericsCodegenVersionConflictException`

Check whether a direct codegen dependency differs from the plugin manifest version.

Remove the independent declaration and align platform components. The plugin provisions its matching codegen.

### Unsupported Gradle plugin capability

**Diagnostic** `OpenApiGeneratorCompatibilityException`

Check whether the running official plugin provides the required `openApiGeneratorExtra` capability.

Consult the [Gradle-specific integration edge](../compatibility.md#current-references-and-integration-edges).

## Response wrappers and shared types

### Expected a shared wrapper but got an ordinary Java model

Find the response schema referenced by the operation. Check for `x-api-wrapper: true` and the
[complete metadata](server-side-adoption.md#check-the-projected-document) in the generator input.
Schemas without wrapper metadata use ordinary Java model generation.

### A BYOC wrapper uses the schema name instead of the Java class name

Check the platform codegen version.

With 1.3.0, use a shared type with the same simple name. Wrapper aliases are part of the 1.4.0 development version.

### An ordinary API or model references a DTO suppressed by BYOC

Check the upstream schema mapping for that DTO.

Configure the same Java type through OpenAPI Generator's `schemaMappings`. See [reuse existing DTOs with BYOC](client-side-adoption.md#optional-reuse-existing-dtos-with-byoc).

### Wrapper metadata is rejected

Check the wrapper and envelope identity and the container name, type and item in the actual input spec.

Correct the producer projection or spec using the [metadata checks](server-side-adoption.md#check-the-projected-document).
Use the metadata to establish identity.

### Grouped OpenAPI is missing wrapper metadata

The filtered document can also fail with `Missing wrapper schema`.

Check which generic handlers Springdoc included and which response types the starter discovered.

Use the unfiltered default document for automatic projection. For an explicitly configured group, verify that the supplied Java response types match the handlers included in the document. See [grouped and filtered documents](server-side-adoption.md#grouped-and-filtered-documents).

## Templates and generated sources

### Template preparation or patch-anchor failure

This includes `TemplatePreparationException` and errors about required patch-anchor drift.

Check the running official generator version and the full diagnostic.

Check the [wrapper template source and required anchors](../architecture/architecture.md#wrapper-template-patching), keep the supported version selection coherent, and report the minimal reproduction.

### Shared Java envelope/container/DTO type cannot compile

Check the compile classpath and the optional BYOC mapping.

Add the shared contract dependency that supplies the Java classes named by the mapping.

### Spring/Jackson classes cannot compile

Check the selected generator library and the Spring Boot and Jackson options and dependencies.

Choose a coherent [client dependency set](client-side-adoption.md#add-the-client-dependencies) for your Spring Boot and Jackson versions.

### Generated files exist but are not compiled

Check Maven source registration or the selected Gradle task and its effective source folder.

Use the [Maven lifecycle](client-side-adoption.md#maven), or Java plugin plus `java-generics-contract` tasks in Gradle. Check JSON/YAML `configFile` and option precedence before adding manual roots.

[Quickstart](../first-client.md) · [Client adoption](client-side-adoption.md) ·
[Server adoption](server-side-adoption.md)
