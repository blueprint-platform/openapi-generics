# Third-party licenses

The root [LICENSE](../LICENSE) applies to OpenAPI Generics project code.
The following files include material distributed under the
[Apache License, Version 2.0](Apache-2.0.txt).

- **OpenAPI Generator.** The Java codegen module adapts upstream
  [Java/model_doc.mustache](https://github.com/OpenAPITools/openapi-generator/blob/v7.27.0/modules/openapi-generator/src/main/resources/Java/model_doc.mustache)
  in its RestClient template. The upstream license and attribution accompany
  the template in the codegen binary and sources JARs. The codegen POM uses
  `MIT AND Apache-2.0` for the combined distribution. MIT covers the project
  code and Apache-2.0 covers the adapted template. Maven and Gradle also
  patch the consumer-selected OpenAPI Generator's `Java/model.mustache` in
  local build output. Keep the upstream license, relevant attributions and a
  modification notice with that template if distributing the prepared template.
- **Gradle Wrapper.** The `gradlew`, `gradlew.bat` and `gradle/wrapper/gradle-wrapper.jar`
  files under `openapi-generics-gradle-plugin`, `quickstart/gradle` and
  `samples/gradle/customer-service` come from Gradle. The scripts retain their
  original copyright headers and the JAR includes its license.
- **Apache Maven Wrapper.** The `mvnw`, `mvnw.cmd` and
  `.mvn/wrapper/maven-wrapper.jar` files under `quickstart/maven` come from
  Apache Maven Wrapper. The scripts retain their original license headers
  and the JAR includes its LICENSE and NOTICE.

Older repository tags also contain OpenAPI Generator Java templates under
`customer-service-client/src/main/resources/openapi-templates`. See the
[OpenAPI Generator 7.15.0 license and copyright notices](https://github.com/OpenAPITools/openapi-generator/blob/v7.15.0/LICENSE).
