plugins {
    java
    id("org.openapi.generator") version "7.28.0"
    id("io.github.blueprint-platform.openapi-generics")
}
repositories { mavenCentral() }
java { toolchain.languageVersion.set(JavaLanguageVersion.of(21)) }
val platformVersion = providers.gradleProperty("platformVersion").get()

dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:4.2.0"))
    implementation("io.github.blueprint-platform:openapi-generics-contract:$platformVersion")
    implementation("org.springframework.boot:spring-boot-starter-restclient")
}

openApiGenerate {
    generatorName.set("java-generics-contract")
    inputSpec.set(file("../spec.yaml").absolutePath)
    outputDir.set(layout.buildDirectory.dir("generated/openapi"))
    library.set("restclient")
    apiPackage.set("example.generated.api")
    modelPackage.set("example.generated.model")
    invokerPackage.set("example.generated.invoker")
    configOptions.set(mapOf(
        "sourceFolder" to "src/gen/java",
        "useSpringBoot4" to "true",
        "useJackson3" to "true",
        "openApiNullable" to "false"
    ))
}
