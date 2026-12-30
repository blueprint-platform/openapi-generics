# Quickstart: your first working client

Follow the [tutorial](../docs/first-client.md) to build a Java client JAR from `spec.yaml` and compile
the accompanying API-use probe. Use **JDK 25 LTS** and internet access for the first build.

## Build the client

Choose one command from `quickstart/`.

```bash
(cd maven && ./mvnw clean verify)
(cd gradle && ./gradlew clean build)
```

On Windows, use `.\mvnw.cmd clean verify` inside `maven/` or `.\gradlew.bat clean build` inside `gradle/`.

## Example versions

| Build | Included wrapper | OpenAPI Generator | Spring Boot BOM |
| --- | --- | --- | --- |
| `maven/` | Maven 3.10.3 | 7.29.0 | 4.1.4 |
| `gradle/` | Gradle 9.9.4 | 7.29.0 | 4.2.1 |

The wrappers download these reproducible build-tool versions and verify the distribution checksums.
Both examples verify generation and compilation using released 1.4.0 artifacts from public
repositories and `spring-boot-starter-restclient` with Jackson 3. The Maven parent supplies the
shared contract. Gradle declares it at the same `platformVersion` as the plugin.

For application architecture, real HTTP verification and coverage harnesses, use the
[sample catalog](../samples/README.md). Those repository development builds have their own bootstrap.
