# openapi-generics-java-codegen-parent

This parent provides ready-made build configuration for a Maven client library that generates and
packages Java bindings. Configure the official OpenAPI Generator execution in that library.
The consumer application declares the resulting JAR as a dependency.
[Complete Maven adoption](../docs/adoption/client-side-adoption.md#maven)

## Configure the client library

```xml
<parent>
  <groupId>io.github.blueprint-platform</groupId>
  <artifactId>openapi-generics-java-codegen-parent</artifactId>
  <version>1.3.0</version>
  <relativePath/>
</parent>
```

In the official generator execution, select `java-generics-contract`. The parent supplies the
platform contract dependency. Set `java.version` for the client library's compilation target and
run Maven with a JDK that supports that target and the build plugins. The
[Boot 4 quickstart](../quickstart/README.md) sets Java 25. Add dependencies for your chosen client
library and any application-owned types, then run `mvn clean verify`.

## What the parent wires

| Stage | Responsibility |
| --- | --- |
| `generate-sources` | Extract selected upstream `Java/model.mustache`, patch wrapper dispatch, overlay platform templates and execute official generation |
| Source registration | Add the default generated Java root; official generator executions also contribute their selected roots |
| `process-sources` | Remove unused imports and normalize generated Java deterministically |

The default root is `target/generated-sources/openapi/src/gen/java`. For custom/multiple outputs,
review source registration **and** normalization includes: the default hygiene include does not
implicitly cover arbitrary output directories. The [multi-spec sample](../samples/generation-coverage/multi-spec-maven-client/README.md)
proves compilation/isolation, not normalization of every custom root.

Set `openapi.generated.java.include.pattern` to make `spotless-apply-generated` include custom
generated Java roots. In 1.4.0 development, that execution keeps its own configuration. Configure
Spotless at the plugin level or in separate executions for handwritten Java.

## One selected upstream toolchain

`openapi-generator.version` aligns the official Maven plugin, `openapi-generator-core`,
`openapi-generator` and upstream template extraction. Set this property to your chosen version within
supported policy to keep those components aligned. The platform codegen version follows the platform
release. [Version roles](../docs/compatibility.md#version-ownership-and-build-coherence)

In 1.4.0 development, the parent's project dependency management covers only
`openapi-generics-contract`, which it supplies at compile scope. Consumer projects own their
framework and runtime versions. If a project relied on this parent for a Springdoc version, declare
that version in the project's dependency management or on the dependency when upgrading.

## Shared envelopes and DTOs

- **BYOE (Bring Your Own Envelope).** The producer selects the envelope. The client reads
  `x-api-wrapper-type` and supplies the shared envelope dependency.
- **BYOC (Bring Your Own Contract).** The client can map an existing Java DTO to a schema.

Upstream owns ordinary API and transport generation. Generated wrappers stay behind the client library adapter.

## Opt out for comparison

`openapi.generics.skip=true` skips platform extraction, patching, overlay and normalization.
It does not change `generatorName`; stock generation also requires choosing upstream `java`.
This property is Maven-specific, not a Gradle API.

## Scope

The parent orchestrates builds; it does not define Java contracts, inspect Spring controllers or
own application runtime behavior. Wrapper model docs are supplied by the shared codegen artifact;
RestClient-specific docs customization does not change ordinary model/enum ownership. Generating
upstream test sources does not by itself register their directory or supply JUnit dependencies.

For Gradle use the [official-plugin integration](../openapi-generics-gradle-plugin/README.md);
Maven parent settings are not Gradle configuration.
