# openapi-generics-java-codegen

The shared **build-time** `java-generics-contract` generator reconstructs Java generic bindings from
OpenAPI metadata. Configure it in the client library build through the
[Maven parent](../openapi-generics-java-codegen-parent/README.md) or
[Gradle plugin](../openapi-generics-gradle-plugin/README.md).
Application runtime classpaths need the generated client and shared contracts it uses.

```java
public class ServiceResponsePageCustomerDto
    extends ServiceResponse<Page<CustomerDto>> {}
```

The generated subclass is a transport binding. Shared Java envelopes/containers own their fields and
behavior; a client adapter should expose those shared contracts to application code.

<a id="what-this-specialization-changes"></a>

## Wrapper reconstruction

`GenericAwareJavaCodegen` extends `JavaClientCodegen`. It validates wrapper metadata, resolves envelope
types and imports, and reconstructs container bindings. It also imports payload types mapped through
Bring Your Own Contract (BYOC) and filters suppressed or reused models. The upstream generator handles
ordinary DTOs, APIs, authentication and transport. It generates models for schemas without wrapper
metadata unless configuration suppresses them or maps them to a shared DTO.

| Input | Effect |
| --- | --- |
| `x-api-wrapper`, `x-api-wrapper-type`, `x-api-wrapper-datatype` | Validate wrapper identity and bind the shared Java envelope |
| Container name/type/item trio | Bind List/Set/Page or a registered application container using the same template path |
| `x-ignore-model` | Keep the OpenAPI schema, suppress duplicate Java model generation and clean ignored model imports |
| `openapi-generics.response-contract.<Model>=<FQCN>` | Optional client-side BYOC mapping; reuse a Java DTO already supplied on the classpath |

`FQCN` means the fully qualified Java class name of the existing contract.

BYOE (Bring Your Own Envelope) envelope identity comes from the **producer** in `x-api-wrapper-type`; there is no second client
envelope declaration. BYOC is separate and optional. Unmapped ordinary DTOs continue through upstream
generation. Derived `x-envelope-import`, `x-envelope-type` and `x-extra-imports` are internal codegen
metadata, not new producer requirements.

The generator consumes OpenAPI; it does not inspect controllers, run Springdoc or guess Java types
at runtime. [Client adoption](../docs/adoption/client-side-adoption.md) gives complete configuration;
[server adoption](../docs/adoption/server-side-adoption.md) defines the producer protocol.

## Template and build ownership

The artifact supplies the small wrapper overlay used by both integrations. Maven extracts upstream
`Java/model.mustache` from the selected OpenAPI Generator (OAG) version and patches its wrapper dispatch; Gradle discovers
that upstream template through the running official plugin classloader. Both overlay this artifact's
resources. They do not redefine its reconstruction semantics.

Invalid wrapper metadata and required template drift fail the build. Invalid optional BYOC
registrations can produce a warning and be skipped. The build integration uses the consumer-selected
OpenAPI Generator runtime. The platform BOM aligns the shared contract and server starter.
[Version ownership](../docs/compatibility.md#version-ownership-and-build-coherence)

## Generated model documentation

With `generateModelDocumentation=true`, the **RestClient-scoped** wrapper doc overlay shows the actual
Java generic binding and shared envelope/container/BYOC identities without links to suppressed local
model `.md` files. It reuses the existing Java wrapper partial; it does not invent a second binding algorithm.

Ordinary RestClient model/enum docs still use upstream partials, and other libraries retain upstream
documentation behavior. This is not a general model-doc fork or a promise that upstream API-documentation
Java examples are copy/paste-ready. Generated test behavior is unchanged: tests are scaffolding, and
consumer test dependencies/source-root registration remain separate from generating files.

## Verify this module

From the repository root:

```bash
mvn -pl openapi-generics-java-codegen -am test
```

Component tests cover metadata/reuse/filtering; real-generator doc regressions cover direct/Page/BYOC/BYOE
bindings, ordinary model/enum preservation and non-RestClient isolation. Maven samples and Gradle E2E
provide separate generation/compilation evidence; application tests establish HTTP interoperability.
