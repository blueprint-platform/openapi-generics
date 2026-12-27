---
layout: default
title: Client-Side Adoption
parent: Adoption Guides
nav_order: 2
has_toc: false
---

# Client-side adoption

Generate a Java client library from an OpenAPI document, then use that library from your application.
The canonical stacks use a RestClient adapter with three build roles.

| Role | Responsibility |
| --- | --- |
| [Producer](server-side-adoption.md) | Owns the HTTP API and publishes its OpenAPI document. Manages its own Spring Boot and Springdoc versions. |
| Client library | Generates and compiles the transport bindings, then packages them in a JAR. Exposes an adapter API with shared Java types. |
| Consumer application | Uses the client JAR as a normal Maven or Gradle dependency and supplies the Spring Boot runtime. Manages its own framework versions and, in Maven, uses its own application parent. |

## Before you start

Save the producer’s OpenAPI document as `spec/customer.yaml` in the client library. You can
also supply a hand-maintained document with the same [wrapper metadata](server-side-adoption.md#check-the-projected-document).
The generator handles unmarked schemas through ordinary upstream Java generation, subject to any
model suppression or reuse settings.

The examples use OpenAPI Generics **1.3.0**, JDK 25 LTS and RestClient with Jackson 3.

| Build | Spring Boot BOM | OpenAPI Generator |
| --- | --- | --- |
| [Maven](#maven) | 4.1.4 | 7.29.0 |
| [Gradle](#gradle) | 4.2.1 | 7.28.0 |

Choose versions for your project within the [supported lines](../compatibility.md#supported-lines).
For a complete first build with bundled wrappers, use the [standalone quickstart](../first-client.md).

## Maven

The reference OpenAPI Generator Maven plugin, 7.29.0, requires Maven 3.9.6 or newer. If you
select another generator version, check that version's Maven requirement.

### Set the parent and toolchain

The codegen parent provides ready-made Maven build configuration for the client library.
You can keep your organization’s parent and manage the same configuration in its POM hierarchy.
Use the [parent’s lifecycle and toolchain configuration](https://github.com/blueprint-platform/openapi-generics/blob/main/openapi-generics-java-codegen-parent/README.md#what-the-parent-wires)
as a reference for plugin dependencies, template preparation before generation, source registration
and normalization. The example below uses the codegen parent.

```xml
<parent>
  <groupId>io.github.blueprint-platform</groupId>
  <artifactId>openapi-generics-java-codegen-parent</artifactId>
  <version>1.3.0</version>
  <relativePath/>
</parent>
<properties>
  <java.version>25</java.version>
  <openapi-generator.version>7.29.0</openapi-generator.version>
</properties>
```

### Configure the generator execution

Add the official generator under `<build><plugins>`.

```xml
<plugin>
  <groupId>org.openapitools</groupId>
  <artifactId>openapi-generator-maven-plugin</artifactId>
  <executions>
    <execution>
      <id>generate-client</id>
      <goals><goal>generate</goal></goals>
      <configuration>
        <generatorName>java-generics-contract</generatorName>
        <inputSpec>${project.basedir}/spec/customer.yaml</inputSpec>
        <library>restclient</library>
        <apiPackage>com.example.client.generated.api</apiPackage>
        <modelPackage>com.example.client.generated.model</modelPackage>
        <invokerPackage>com.example.client.generated.invoker</invokerPackage>
        <configOptions>
          <useSpringBoot4>true</useSpringBoot4>
          <useJackson3>true</useJackson3>
          <openApiNullable>false</openApiNullable>
        </configOptions>
      </configuration>
    </execution>
  </executions>
</plugin>
```

In this example the parent aligns the official plugin, generator dependencies and upstream templates. To select another
supported generator version, set `openapi-generator.version` in this module. Add the
[client dependencies](#add-the-client-dependencies) and run `mvn clean verify` in the client library.

## Gradle

Apply both plugins in the client library. Plugin IDs resolve through the Gradle Plugin Portal.
Project dependencies resolve through Maven Central. For this JDK 25 example, use the repository's
Gradle 9.9.4 reference wrapper or a compatible Gradle version.

```kotlin
plugins {
    `java-library`
    id("org.openapi.generator") version "7.28.0"
    id("io.github.blueprint-platform.openapi-generics") version "1.3.0"
}

repositories { mavenCentral() }

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

openApiGenerate {
    generatorName.set("java-generics-contract")
    inputSpec.set(file("spec/customer.yaml").absolutePath)
    outputDir.set(layout.buildDirectory.dir("generated/customer"))
    library.set("restclient")
    apiPackage.set("com.example.client.generated.api")
    modelPackage.set("com.example.client.generated.model")
    invokerPackage.set("com.example.client.generated.invoker")
    configOptions.set(mapOf(
        "sourceFolder" to "src/gen/java",
        "useSpringBoot4" to "true",
        "useJackson3" to "true",
        "openApiNullable" to "false"
    ))
}
```

Add the [client dependencies](#add-the-client-dependencies) and run
`./gradlew build --configuration-cache`. The Java plugin integration compiles the selected
generation task’s output automatically. The canonical stack uses a named generation task for its
customer API. [Canonical Gradle client build](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/gradle/customer-service/client/build.gradle.kts)

## Add the client dependencies

### Shared Java contracts

Add the Java contracts used by the generated source and the adapter API.

- **Maven.** The codegen parent supplies `openapi-generics-contract`. With your own POM hierarchy,
  declare it in compile scope when using platform types. Use compile scope for application-owned
  contracts exposed by the adapter.
- **Gradle.** Declare `openapi-generics-contract` with `api` at the same version as the platform
  plugin. Use `api` for application-owned contracts exposed by the adapter.

The examples above use 1.3.0, which supplies the contract through the Maven parent or the explicit
Gradle dependency. The [optional platform BOM](server-side-adoption.md#optional-align-platform-dependencies)
planned for 1.4.0 aligns the contract and server starter. Choose the matching codegen parent or
Gradle plugin version separately.

### Framework and transport dependencies

In the canonical stacks, the client library compiles against the application’s framework. Import
`org.springframework.boot:spring-boot-dependencies` in the client library using the corresponding
Boot version. Scope the RestClient starter and Jakarta annotations for compilation.

| Dependency or version management | Maven | Gradle |
| --- | --- | --- |
| Boot BOM in the library | Import in `dependencyManagement` | `compileOnly(platform(...))` |
| `org.springframework.boot:spring-boot-starter-restclient` and `jakarta.annotation:jakarta.annotation-api` | `provided` | `compileOnly` |

Use a regular runtime-capable dependency for transport components the adapter itself owns. For
example, the Maven adapter configures Apache HttpClient and declares `httpclient5` at compile scope.
[Canonical Maven library POM](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/spring-boot-4/customer-service-client/pom.xml) ·
[Canonical Gradle library build](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/gradle/customer-service/client/build.gradle.kts)

### Gradle dependency exposure and runtime ownership

If the adapter exposes generated signatures containing Spring or Jackson types and the app supplies
those libraries at runtime, use `compileOnlyApi` for those types. Supply the versions on the app’s
compile classpath through its Boot BOM or matching constraints. If the library declares these
dependencies without versions, add BOM constraints to its test compile classpath as well.
A standalone library that supplies its own framework runtime uses `implementation` for internal
types and `api` for types in public signatures.
[Gradle Java Library scopes](https://docs.gradle.org/current/userguide/java_library_plugin.html#sec:java_library_declarable_configurations)

## Envelope and container identity come from the producer

The spec identifies the Java envelope and any shared container. For example, the platform page
metadata generates a wrapper that extends `ServiceResponse<Page<CustomerDto>>`.

With Bring Your Own Envelope (BYOE), the producer selects an application-owned envelope and the
client reads its identity from the spec. If the producer uses an
[application envelope](server-side-adoption.md#choose-the-envelope) or a
[registered container](server-side-adoption.md#register-an-application-container), add the
corresponding shared Java dependency to the client library.

## Optional: reuse existing DTOs with BYOC

With Bring Your Own Contract (BYOC), a DTO can come from an existing Java module. Map its OpenAPI
schema name to the fully qualified Java class name and add the shared artifact as a dependency.
The generator suppresses the local model and uses the shared type in reconstructed wrappers.
Schemas without a reuse mapping follow ordinary upstream generation unless explicitly suppressed.

In Maven, add the mapping inside the generator execution’s `<configuration>`.

```xml
<additionalProperties>
  <additionalProperty>openapi-generics.response-contract.CustomerDto=com.example.contract.CustomerDto</additionalProperty>
</additionalProperties>
```

In Gradle, add the same mapping inside the generation task.

```kotlin
additionalProperties.put(
    "openapi-generics.response-contract.CustomerDto",
    "com.example.contract.CustomerDto"
)
```

Use the OpenAPI schema name in the key. With 1.3.0, the shared Java class must have the same simple
name for wrapper reconstruction. The 1.4.0 development version also supports a different simple
name, such as `CustomerDto=com.example.contract.SharedCustomer`.

If the same schema also appears in an ordinary API signature or model, configure the equivalent
upstream OpenAPI Generator `schemaMappings` entry. Upstream uses that mapping for ordinary
references once the duplicate model has been suppressed. Use the same Java type in both mappings
and check that it is on the client library's compile classpath.

## Keep generated types behind the client boundary

Expose an adapter operation that returns a stable type such as
`ServiceResponse<Page<CustomerDto>>`. Keep the generated API, invoker and concrete wrappers in the
client library. Map generated DTOs to application types in the adapter, or use BYOC when a shared
DTO already defines the contract.

## Use the library in the consumer application

Add the client JAR as a compile dependency in Maven or an `implementation` dependency in Gradle.
The canonical Gradle application uses `implementation(project(":client"))` because the library is
in the same build. Use the published library coordinates when the JAR comes from an artifact repository.

Declare `spring-boot-starter-restclient` in the application and manage its version through the
application’s Boot parent or BOM. Configure the producer URL and call the adapter from the
application’s service layer.
[Canonical Maven application POM](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/spring-boot-4/customer-service-consumer/pom.xml) ·
[Canonical Gradle application build](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/gradle/customer-service/consumer/build.gradle.kts)

## Verify the result

Compile the client library and check that the wrapper extends the expected envelope with the
expected payload. For BYOC, check that the generated code uses the shared DTO. Run an application
test that calls the producer over HTTP and verifies deserialization. The [Gradle acceptance tests](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/gradle/customer-service/README.md#build-and-acceptance-verification)
exercise the full path through both applications. The [Maven Boot 4 stack](https://github.com/blueprint-platform/openapi-generics/tree/main/samples/spring-boot-4)
shows the same consumer and client library boundary with explicit DTO mapping. Its
[client tests](https://github.com/blueprint-platform/openapi-generics/blob/main/samples/spring-boot-4/customer-service-client/README.md#build-and-use)
check generated HTTP calls against MockWebServer.

[Troubleshooting](troubleshooting.md) · [Compatibility](../compatibility.md)
