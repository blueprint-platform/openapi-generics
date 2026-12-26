# Two specifications, one Maven client artifact

`MultiSpecGenerationProbe` references generated API/wrapper types from two executions. If an execution
is missing, changes package, or loses output during cleanup, normal Java compilation fails. This is
build-time evidence, not runtime HTTP interoperability or an application boundary design.

## Execution map

| Execution | Existing input | Output under `target/generated-sources` | Package suffix |
| --- | --- | --- | --- |
| `generate-customer-client` | `../../spring-boot-3/spec/customer-api-docs.yaml` | `customer/src/gen/java` | `generationcoverage.customer.*` |
| `generate-service-response-client` | `../../type-coverage/service-response/spec/service-response-coverage.yaml` | `service-response/src/gen/java` | `generationcoverage.serviceresponse.*` |

Each execution owns its output, API/model/invoker packages, cleanup and BYOC (Bring Your Own
Contract) mappings. Both generate RestClient code for Spring Boot 4 and Jackson 3. The module
compiles with Java 25 and the Spring Boot 4.2.1 BOM.

| Execution | OpenAPI schema → shared Java type | Wrapper bindings checked at compile time |
| --- | --- | --- |
| `generate-customer-client` | `CustomerDto` → `CustomerDto` (same name) | `ServiceResponse<CustomerDto>` and `ServiceResponse<Page<CustomerDto>>` |
| `generate-service-response-client` | `CoverageStatus` → `CoverageState` (different name) | `ServiceResponse<CoverageState>` and `ServiceResponse<Page<CoverageState>>` |

The two executions use `openapi-generics.response-contract.<Schema>` to bind wrapper arguments to
shared types. The different-name mapping uses the 1.4.0-SNAPSHOT codegen from this checkout. `CoverageState` comes from the existing `service-response-contract` dependency and
uses the schema's wire values `ACTIVE`, `PASSIVE` and `EXPERIMENTAL`. The service-response execution
also sets OpenAPI Generator's `schemaMappings` entry for `CoverageStatus` because ordinary DTOs
reference that schema. The probe checks that `TypeSummaryDto#getStatus()` returns `CoverageState`.

## Run and inspect

After [platform setup](../../README.md#repository-build-and-local-runtime-setup), from repository root:

```bash
mvn -f samples/pom.xml -pl generation-coverage/multi-spec-maven-client -am clean verify
```

Inspect the two output roots and `src/main/java/.../MultiSpecGenerationProbe.java`. The probe also
references the async API and representative scalar, list, page and application-container wrappers.

Compilation verifies source registration and isolation. It does not establish that the Maven parent's
default normalization include covers every custom output root; source registration and normalization
are separate checks. This module has no Boot runtime, transport customization or HTTP acceptance test.
