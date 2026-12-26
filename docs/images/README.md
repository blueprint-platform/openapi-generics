---
layout: default
title: Visual assets
nav_exclude: true
search_exclude: true
---

# Visual assets

| Visual | Source | Published asset |
| --- | --- | --- |
| [Generated Java models](https://github.com/blueprint-platform/openapi-generics/blob/main/README.md#compare-generated-java-models) | [Comparison SVG](proof/generic-binding-comparison.svg) | SVG in the README |
| [Architecture overview](../architecture/architecture.md#architecture-overview) | [Architecture SVG](architecture/openapi-generics-architecture.svg) | SVG on GitHub Pages |
| GitHub repository social preview | [Social preview SVG](social/social-preview.svg) | [Social preview PNG](social/social-preview.png), 1280×640 |

The maintainer **manually uploads the social PNG to GitHub repository settings**. Git does not update
that setting. Keep the SVG and PNG together even though public Markdown does not embed the card.
After editing the social SVG, export it in a browser at its declared size and check full/half-size readability.

## Version lifecycle

The social preview introduces the project, the architecture diagram explains ownership, and the
comparison shows generated output. The [compatibility reference](../compatibility.md) records
supported lines, exact verification versions and integration boundaries.

After updating an upstream reference version, rerun verification and update the record below if the
output matches. Update the artwork when its message, architecture or verified code excerpt changes.
Edit the SVG source directly.

## Proof verification

Verified with **OpenAPI Generics 1.3.0**, **OpenAPI Generator 7.28.0**, **RestClient** and
**Boot 4/Jackson 3**, with DTO reuse disabled.
Input: [canonical customer snapshot](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/gradle/customer-service/spec/customer-api-docs.json).
Options: `useSpringBoot4=true`, `useJackson3=true`, `serializationLibrary=jackson`, `openApiNullable=false`.

Use the [standalone Gradle consumer example](https://github.com/blueprint-platform/openapi-generics/blob/main/openapi-generics-gradle-plugin/README.md#standalone-consumer-example)
with that input. Generate and compile `java-generics-contract` first. For the stock run, use a
separate build with the same input and options and select `java`. Register the stock generated Java
source directory and make `compileJava` depend on `openApiGenerate`. For both builds, leave BYOC
mappings unset and compare `ServiceResponsePageCustomerDto.java`.
Stock output declares `PageCustomerDto data` / `Meta meta`; the platform binding extends
`ServiceResponse<Page<CustomerDto>>`. `CustomerDto` remains ordinarily generated in both outputs.
The visual omits imports, annotations, accessors and other boilerplate; it is not a complete source listing.
