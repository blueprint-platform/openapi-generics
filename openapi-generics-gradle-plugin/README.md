# OpenAPI Generics Gradle Plugin

Apply this plugin alongside the official OpenAPI Generator plugin in the Gradle client library.
The library generates and compiles the bindings into a JAR. The consumer application uses that JAR
as a dependency. The canonical stack exposes a shared-contract adapter and keeps the generated API
and invoker in the library. [Canonical web stack](../samples/gradle/customer-service/README.md)

The standalone example uses released platform **1.3.0**. Resolve plugin IDs through the Gradle Plugin
Portal and library dependencies through Maven Central.

## Prerequisites and version roles

| Tool | Supported and tested versions |
| --- | --- |
| Java | 17+ for platform artifacts. Plugin checks use JDK 21, and the Boot 4 sample uses JDK 25. |
| Gradle | 9.x supported. 9.0.0 minimum tested distribution, 9.9.4 reference wrapper. |
| OpenAPI Generator | 7.x supported. Gradle integration checks use 7.25.0 as the API and verified capability baseline, 7.28.0 as the reference and 7.24.0 as the negative case. |

- Choose a JDK supported by your Gradle distribution and application stack.
- Apply and select the version of `org.openapi.generator` in the client library. The platform integrates with that selection.
- Put shared envelope and container types and any BYOC contracts on the client's compile classpath. Add the dependencies required by the selected upstream library and serialization options.

Repository references are verification inputs. The `openApiGeneratorExtra` capability edge applies to Gradle only.
See the [platform-wide compatibility policy](../docs/compatibility.md) for Maven and the general 7.x line.
Production official API dependencies are `compileOnly` at the minimum baseline. Functional and E2E tests select their runtime independently.

## Standalone consumer example

This direct-consumption example uses JDK **25 LTS**, Spring Boot **4.2.1** and Jackson 3.
Choose the client library and runtime dependencies for your application.
[Supported Spring Boot lines](../docs/compatibility.md#supported-lines)

### Plugin repositories

In `settings.gradle.kts`, configure plugin discovery.

```kotlin
pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}
rootProject.name = "customer-client"
```

### Client library build

In `build.gradle.kts`, configure the library that exposes its generated API to a Spring Boot 4 application with Jackson 3.

```kotlin
plugins {
    `java-library`
    id("org.openapi.generator") version "7.28.0"
    id("io.github.blueprint-platform.openapi-generics") version "1.3.0"
}

repositories {
    mavenCentral()
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

val bootBom = "org.springframework.boot:spring-boot-dependencies:4.2.1"

dependencies {
    compileOnly(platform(bootBom))
    api("io.github.blueprint-platform:openapi-generics-contract:1.3.0")
    compileOnlyApi("org.springframework:spring-web")
    compileOnlyApi("tools.jackson.core:jackson-databind")
    compileOnly("jakarta.annotation:jakarta.annotation-api")
    testCompileOnly(platform(bootBom))
}

openApiGenerate {
    generatorName.set("java-generics-contract")
    inputSpec.set(layout.projectDirectory.file("spec/customer.yaml").asFile.absolutePath)
    outputDir.set(layout.buildDirectory.dir("generated/customer"))
    library.set("restclient")
    apiPackage.set("com.example.client.generated.api")
    modelPackage.set("com.example.client.generated.model")
    invokerPackage.set("com.example.client.generated.invoker")
    configOptions.set(mapOf(
        "sourceFolder" to "src/gen/java",
        "useSpringBoot4" to "true",
        "useJackson3" to "true",
        "serializationLibrary" to "jackson",
        "openApiNullable" to "false"
    ))
}
```

This profile generates `jakarta.annotation.Generated`, `Nonnull` and `Nullable`, supplied by
`jakarta.annotation-api` above. `testCompileOnly(platform(bootBom))` supplies version constraints
when the library's test compile classpath resolves its `compileOnlyApi` dependencies.

### Consumer application dependencies

The generated API exposes Spring response types, and `ApiClient` exposes `RestClient` and
`JsonMapper`. The application provides their runtime dependencies and the BOM constraints that
resolve the versionless `compileOnlyApi` declarations on its compile classpath. For example, a
Boot application in the same build can declare the following dependencies.

```kotlin
dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:4.2.1"))
    implementation(project(":customer-client"))
    implementation("org.springframework.boot:spring-boot-starter-restclient")
}
```

### Run generation and compilation

Place the OpenAPI document at `spec/customer.yaml`. Run this example with JDK 25 and the Gradle
9.9.4 reference wrapper:

```bash
./gradlew build --configuration-cache
```

The [canonical stack](../samples/gradle/customer-service/README.md) uses the same application-owned
runtime and hides the generated API behind an adapter. Its producer selects Springdoc and publishes
the spec. Client generation reads that spec from disk.
[Dependency exposure and runtime ownership](../docs/adoption/client-side-adoption.md#gradle-dependency-exposure-and-runtime-ownership)

## Configuration and generated-source wiring

Consumers own the spec, generator name, output, library, packages and ordinary options. The platform provisions only the matching `openapi-generics-java-codegen` artifact, using its own plugin version. Do not add a second codegen version; conflicting direct declarations fail explicitly.

For every `GenerateTask` selecting `java-generics-contract`, the plugin:

1. Discovers upstream `Java/model.mustache` through the running official plugin classloader, patches required dispatch anchors and overlays the platform wrapper template. Missing/ambiguous ownership or patch drift fails explicitly.
2. Wires the selected task's generator classpath and preparation dependency, including custom tasks.
3. With the Java plugin, registers the task's output/effective `sourceFolder` in main Java sources and wires compilation to generation.
4. Normalizes generated Java as the generation task's final action, before output snapshots. Consumers do not need to apply Spotless.

No manual `sourceSets`, `compileJava.dependsOn`, template extraction or generator classpath workaround is required. Upstream `configFile` binding is respected: `configOptions` overrides task `additionalProperties`, then config-file values, then defaults. File contents are tracked for configuration-cache invalidation. Generation, registration and normalization share the same source root.

### Custom generation tasks

Custom tasks use the official task type and the same selection rule.

```kotlin
import org.openapitools.generator.gradle.plugin.tasks.GenerateTask

// Place the import at the top of build.gradle.kts.
tasks.register<GenerateTask>("generateOrders") {
    generatorName.set("java-generics-contract")
    inputSpec.set(file("spec/orders.yaml").absolutePath)
    outputDir.set(layout.buildDirectory.dir("generated/orders"))
    library.set("restclient")
    apiPackage.set("com.example.orders.api")
    modelPackage.set("com.example.orders.model")
    invokerPackage.set("com.example.orders.invoker")
}
```

Use separate outputs/packages for multiple tasks. Non-selected tasks retain ordinary upstream behavior and consumer `templateDir` settings. The platform owns effective templates for selected tasks. To use stock generation, select upstream `java`; Maven's `openapi.generics.skip` is not a Gradle opt-out API.

### Generated model documentation

When `generateModelDocumentation` is enabled, the shared codegen artifact supplies a RestClient-only
wrapper doc overlay: it shows the Java generic binding and shared identities without broken local
links to suppressed models. Ordinary model/enum docs remain upstream-owned. API doc examples and
generated tests are not rewritten by this feature; generating tests does not register a test source root.

## Envelope ownership, optional DTO reuse and contract authority

Java contracts are authoritative. OpenAPI is their projection and the protocol between producer and codegen. A generated wrapper such as `ServiceResponsePageCustomerDto extends ServiceResponse<Page<CustomerDto>>` binds concrete generic parameters for transport/deserialization; it is not another contract definition.

### Bring your own envelope (BYOE)

The producer configures `openapi-generics.envelope.type` and emits `x-api-wrapper-type`. The client derives
the envelope identity and imports from that metadata. Supply the application-owned envelope and container
dependencies to the client. BYOE requires a concrete class with one generic parameter and one direct payload
field of that parameter's type.

### Bring your own contract (BYOC)

Map schema names to shared Java models through generator `additionalProperties`, independently of envelope identity.

```kotlin
// Inside the selected GenerateTask configuration:
additionalProperties.put(
    "openapi-generics.response-contract.CustomerDto",
    "com.example.contract.CustomerDto"
)
```

Also declare your actual shared contract dependency, for example `api(project(":customer-contract"))` in a multi-project consumer build. Mapping alone does not supply a classpath dependency. Built-in List/Set/Page and explicitly registered application containers use the same metadata-driven reconstruction semantics as Maven. See [client adoption](../docs/adoption/client-side-adoption.md) and [server adoption](../docs/adoption/server-side-adoption.md) for supported shapes and configuration.

## Repository verification and development

The published plugin implementation lives in `src/main`. This build's `build.gradle.kts` declares
the plugin ID, entry point, and dependencies, and configures repository verification and publication.

Unit tests live in `src/test`. The `functionalTest` suite exercises plugin behavior with TestKit
fixtures. The separate `e2eTest` suite generates and compiles Java clients with the real generator.
Its `prepareRealCodegenRepository` task installs the codegen and client contract artifacts into an
isolated Maven repository for the test consumers. Both suites resolve the plugin under test from a
separate local publication repository. Shared test helpers live in `src/testSupport`.

From this plugin directory, use JDK 21. The real-codegen E2E setup also needs Maven on `PATH`
or an executable selected through `MAVEN_EXECUTABLE`.

```bash
./gradlew check
./gradlew e2eTest
```

`check` also creates unit-only JaCoCo reports: XML at
`build/reports/jacoco/test/jacocoTestReport.xml` and HTML at
`build/reports/jacoco/test/html/index.html`. Run `./gradlew test jacocoTestReport` for that report alone.
All production plugin classes are included. For combined unit + nested Functional/TestKit +
real-codegen E2E coverage, run:

```bash
./gradlew check e2eTest jacocoCombinedReport -PcombinedCoverage=true
```

CI uploads `build/reports/jacoco/jacocoCombinedReport/jacocoCombinedReport.xml` to Codecov under the
`gradle-plugin` flag. The HTML report is in `html/index.html` beside the XML file.

The opt-in harness instruments only plugin classes in nested Gradle JVMs and collects execution data
over loopback sockets, including after expected failures. Collection runs serially and retains the
configuration-cache assertions. The combined report covers unit, fixture and real-codegen tests.
The separate Boot application stack has its own verification. Normal verification and the unit-only
report run without the nested agent or sockets.

Codecov compares the flag against its automatic baseline with a 2% tolerance. Repository-wide
aggregate and patch checks include all reported production code. Coverage shows which lines ran.
The assertions establish the behavior checked at each layer.

| Layer | Evidence |
| --- | --- |
| Unit | Plugin-owned selection, source layout/precedence, compatibility/version guards, template ownership/patching and normalization |
| Functional/TestKit | Gradle application/lifecycle, classpath/source/task wiring, mixed/multiple tasks and configuration cache |
| Real-codegen E2E | Actual shared reconstruction artifact, generation, compilation and cache behavior; model-focused, with no Boot runtime |
| [Canonical Boot 4 stack](../samples/gradle/customer-service/README.md) | Real producer/consumer applications, direct/page HTTP deserialization, errors, snapshot equality and clean-build cache reuse |

The model-only E2E fixtures select Jakarta annotations with `useJakartaEe`. The
[Maven Boot 3.5 stack](../samples/spring-boot-3/customer-service-client/README.md) and the server
starter tests verify Boot 3.5 runtime behavior. The public Gradle path and the canonical Gradle
application use Boot 4 and Jackson 3.

The repository sample uses `includeBuild` and restricted `mavenLocal()` to test this checkout. Those are development mechanisms, not release-consumer prerequisites. Standalone consumers use explicit plugin versions, Gradle Plugin Portal for plugin discovery, and Maven Central for project dependencies as above.
