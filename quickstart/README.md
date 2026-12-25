# Quickstart: your first working client

Follow the [tutorial](../docs/first-client.md). Choose `maven/` or `gradle/`; both read `spec.yaml`,
compile the same small API-use probe and package the client library as a JAR. Use JDK 25 LTS and
internet access for the first build.
The included wrappers download Maven 3.10.3 or Gradle 9.9.4 and verify the distribution checksum.
These are the example's reproducible build-tool versions.

From `quickstart/`, choose one:

```bash
(cd maven && ./mvnw clean verify)
(cd gradle && ./gradlew clean build)
```

On Windows, use `.\mvnw.cmd clean verify` inside `maven/` or `.\gradlew.bat clean build` inside `gradle/`.

No root reactor install, live producer, composite build or local repository is required. All platform
inputs are released 1.3.0 artifacts. The Maven parent supplies the shared contract, while Gradle
declares it at the same `platformVersion` as the plugin. Both examples use
`spring-boot-starter-restclient` with Jackson 3 and a Spring Boot BOM (4.1.4 for Maven, 4.2.1 for
Gradle). The examples verify generation and compilation.

For application architecture, real HTTP verification and coverage harnesses, use the
[sample catalog](../samples/README.md). Those repository development builds have their own bootstrap.
