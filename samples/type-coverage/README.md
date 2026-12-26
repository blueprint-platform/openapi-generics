# Generic shape verification

Use these harnesses to inspect OpenAPI metadata and generated Java bindings for different response shapes.
For examples of how to structure an application, see the [customer web stacks](../README.md).

| Harness | Envelope owner | Containers |
| --- | --- | --- |
| [service-response](service-response/README.md) | Platform `ServiceResponse<T>` | List/Set/Page plus application `Window<T>` and `Batch<T>` |
| [byoe-response](byoe-response/README.md) | Application `ApiResponse<T>` | List/Set/Page plus application `Paging<T>` and `Window<T>` |

Each harness has `contract`, `producer`, `client` and `consumer` modules and committed `spec` inputs.
Maven runs the producer snapshot tests and compiles the generated client and consumer to check the Java types.
Both harnesses use Java 25, Spring Boot 4.2.1 and Jackson 3. Producers use Springdoc 3.3.1.
The harness consumers expose HTTP routes for manual probes. Use those routes to inspect runtime JSON
and the build checks to verify projected schemas and generated types. `clean verify` covers snapshots
and generated compilation. The manual probes cover runtime HTTP for the routes you call.

The harnesses call generated APIs and use generated DTOs directly to test code generation. For an
application, expose the shared envelope and container types through a client adapter that owns the
generated transport details.

## Run the checks

After [platform/sample setup](../README.md#repository-build-and-local-runtime-setup), from repository root:

```bash
mvn -f samples/type-coverage/pom.xml clean verify
```

For the complete maintained Maven path use `mvn -f samples/pom.xml clean verify`. To target a single
family without relying on aggregator selection, use `mvn -f samples/type-coverage/service-response/pom.xml clean verify`
or its `byoe-response` equivalent after installing the required platform artifacts.

Review generated spec diffs before accepting snapshot changes. Async coverage is representative MVC
unwrapping, not arbitrary nested generic or reactive support. BYOE (Bring Your Own Envelope) selects the producer envelope;
optional BYOC (Bring Your Own Contract) DTO reuse is a separate client concern and is not required by these harnesses.

[Compatibility scope](../../docs/compatibility.md#contract-scope) ·
[Runtime application acceptance](../gradle/customer-service/README.md#build-and-acceptance-verification)
