pluginManagement {
    plugins {
        id("io.github.blueprint-platform.openapi-generics")
            .version(providers.gradleProperty("platformVersion").get())
    }
    repositories {
        exclusiveContent {
            forRepository { gradlePluginPortal() }
            filter {
                includeGroup("io.github.blueprint-platform.openapi-generics")
                includeGroup("org.openapi.generator")
                includeModule("org.openapitools", "openapi-generator-gradle-plugin")
            }
        }
        mavenCentral()
    }
}
rootProject.name = "first-client"
