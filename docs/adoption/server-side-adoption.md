---
layout: default
title: Server-Side Adoption
parent: Adoption Guides
nav_order: 1
has_toc: false
---

# Server-side adoption

The producer is the Spring MVC application that owns the HTTP API and publishes its OpenAPI
document. The server starter adds Java envelope and container identities to the Springdoc output.
The [client library build](client-side-adoption.md) uses that document to generate and package the
Java client. Your producer keeps its application build and framework version management.

## Add the projection dependencies

Add the starter and Springdoc to your Spring MVC application. The examples use released platform
version **1.3.0** and follow these Java 25 producer samples.

| Build | Spring Boot | Springdoc |
| --- | --- | --- |
| [Maven](#maven) | 4.1.4 | 3.3.1 |
| [Gradle](#gradle) | 4.2.1 | 3.3.1 |

Select Springdoc for your application's [Spring Boot line](../compatibility.md#supported-lines).

### Maven

Add these entries under `dependencies` in the producer POM.

```xml
<dependency>
  <groupId>io.github.blueprint-platform</groupId>
  <artifactId>openapi-generics-server-starter</artifactId>
  <version>1.3.0</version>
</dependency>
<dependency>
  <groupId>org.springdoc</groupId>
  <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
  <version>3.3.1</version>
</dependency>
```

[Canonical Maven producer POM](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/spring-boot-4/customer-service/pom.xml)

### Gradle

Add these entries to the producer’s `build.gradle.kts`.

```kotlin
dependencies {
    implementation("io.github.blueprint-platform:openapi-generics-server-starter:1.3.0")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.3.1")
}
```

[Canonical Gradle producer build](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/gradle/customer-service/producer/build.gradle.kts)

## Optional: align platform dependencies

The BOM on `main` shows the behavior planned for 1.4.0. It manages the server starter and shared
contract at the same release. Use the versioned dependencies above for 1.3.0. Select Springdoc
separately for your Boot line.
[Upgrade guidance for earlier BOM imports](../compatibility.md#upgrading-the-platform-bom)

With the 1.4.0 BOM, set `openapi-generics.version` to the BOM version in Maven and add this import.
Then declare the starter and any directly used platform contract in `dependencies` without versions.

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>io.github.blueprint-platform</groupId>
      <artifactId>openapi-generics-platform-bom</artifactId>
      <version>${openapi-generics.version}</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>
```

In Gradle, use `platform(...)` with `platformVersion` set to the BOM version.

```kotlin
dependencies {
    implementation(platform("io.github.blueprint-platform:openapi-generics-platform-bom:$platformVersion"))
    implementation("io.github.blueprint-platform:openapi-generics-server-starter")
    implementation("io.github.blueprint-platform:openapi-generics-contract")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.3.1")
}
```

## Choose the envelope

Use `ServiceResponse<T>` as the default envelope with no extra configuration. An endpoint can
return `ResponseEntity<ServiceResponse<Page<CustomerDto>>>` using its normal Spring MVC mapping.

To use an application-owned envelope (BYOE, Bring Your Own Envelope), configure its Java class in
the producer’s application configuration.

```yaml
openapi-generics:
  envelope:
    type: com.example.contract.ApiResponse
```

The envelope must be a concrete, subclassable class with one generic parameter and one direct
payload field of that type, such as `T data`. Put collections in the endpoint’s type argument, for
example `ApiResponse<List<CustomerDto>>`. Give the generated subclass access to a no-argument
constructor and ensure your client can deserialize the inherited properties. Publish the envelope
as a shared Java dependency for the client library.

## Supported response shapes

| Payload | Example |
| --- | --- |
| Direct value/object | `ServiceResponse<CustomerDto>` |
| Built-in collection | `ServiceResponse<List<CustomerDto>>`, `ServiceResponse<Set<CustomerDto>>` |
| Shared platform page | `ServiceResponse<Page<CustomerDto>>` |
| Registered application container | `ServiceResponse<Window<CustomerDto>>` |

BYOE supports the same payload shapes. Use `Page<T>` from the platform contract module. The starter
projects responses wrapped in `ResponseEntity` and supported MVC async types such as
`CompletionStage`, `DeferredResult` and `WebAsyncTask`. Use `@Schema(enumAsRef = true)` for enum payloads.

Keep component schema names aligned with the Java simple type names. See the [full shape boundaries](../compatibility.md#contract-scope)
for the limits on nested generic graphs and non-MVC integrations.

## Register an application container

For `ServiceResponse<Window<CustomerDto>>` or `ApiResponse<Window<CustomerDto>>`, register the
container type and its item collection property.

```yaml
openapi-generics:
  containers:
    - type: com.example.contract.Window
      item-property: items
```

Use a concrete class or record with one type parameter, `T`. The declared item property must use
that parameter directly as `List<T>` or `Set<T>`. Add the shared container artifact to the client library.

## Check the projected document

Start the producer and open `/v3/api-docs` or `/v3/api-docs.yaml`. Follow the target operation’s
response schema reference and check the wrapper extensions.

| Metadata | What to check |
| --- | --- |
| `x-api-wrapper` | The Boolean `true` marks the wrapper. |
| `x-api-wrapper-type` | The fully qualified name of the selected Java envelope. |
| `x-api-wrapper-datatype` | The projected payload name, such as `PageCustomerDto`. |
| `x-data-container` | The container's semantic or simple name, such as `Page` or `Window`. |
| `x-data-container-type` | The fully qualified name of the shared Java container. |
| `x-data-item` | The concrete item type, such as `CustomerDto`. |
| `x-ignore-model` | Retains a schema and suppresses duplicate Java generation. Required wrappers must be emitted. |

A direct payload uses the wrapper fields. A container response also needs all three container fields.
The [projection protocol](../architecture/architecture.md#projection-protocol) shows a page example.

Save the verified document as input to client generation. Review its diff whenever the HTTP contract
changes. [Type and envelope samples](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/type-coverage/README.md)

### Grouped and filtered documents

Use the unfiltered default document for automatic projection. The starter discovers generic
response types across the MVC application. A default document that excludes generic handlers through
path, package, or method filters, or through hidden operations, can fail projection because their
wrapper schemas are absent.

Springdoc groups do not receive the starter customizer automatically. If your application can
provide the exact set of Java response types for a group, supply them through a
`ResponseTypeDiscoveryStrategy` used by a group-specific `OpenApiPipelineOrchestrator` and attach
`orchestrator::run` with `GroupedOpenApi.Builder.addOpenApiCustomizer`. The application must keep
that set aligned with the handlers Springdoc includes after all filters and hidden-operation rules.
Verify the wrapper references and metadata in the generated group document before using it for
client generation.

[Maven or Gradle client adoption](client-side-adoption.md) ·
[Compatibility reference](../compatibility.md) · [Architecture](../architecture/architecture.md)
