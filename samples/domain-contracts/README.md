# Application-owned customer contracts

`customer-contract` contains the framework-independent `CustomerDto` shared by the Maven customer
producer and its client library's stable adapter API. It is a sample application contract, not the
platform's envelope/container authority.

The Boot 3 Maven client binds `CustomerDto` directly through a BYOC (Bring Your Own Contract)
mapping. The Boot 4 Maven client generates a transport DTO and maps it to this shared type in
`CustomerDtoMapper`. BYOC requires both the dependency and an explicit schema-name → Java-type
mapping. The multi-spec Maven harness and canonical Gradle stack also demonstrate that path.

```xml
<dependency>
  <groupId>io.github.blueprint-platform.samples</groupId>
  <artifactId>customer-contract</artifactId>
  <version>1.3.1-SNAPSHOT</version>
</dependency>
```

Build/install it as part of the [Maven samples](../README.md#repository-build-and-local-runtime-setup).
Do not copy these sample coordinates as a public platform dependency; supply your own contract module.

[Optional BYOC configuration](../../docs/adoption/client-side-adoption.md#optional-reuse-existing-dtos-with-byoc) ·
[Client library example](../spring-boot-4/customer-service-client/README.md)
