# RestClient transport interoperability

Test multipart uploads, binary downloads and form-encoded requests alongside `ServiceResponse<T>`
reconstruction. Upstream templates generate the RestClient code. The application's HTTP stack handles serialization.

The harness uses Java 25, Spring Boot 4.2.1 and Jackson 3. The producer uses Springdoc 3.3.1.

## Routes and modules

### Producer routes

| Scenario | Producer route | Result |
| --- | --- | --- |
| Multipart file + JSON metadata | `POST /transport/multipart` | `ServiceResponse<UploadResultDto>` |
| Binary | `GET /transport/binary/{documentId}` | Spring `Resource` / octet stream |
| Form-urlencoded | `POST /transport/form` | `ServiceResponse<RegistrationResultDto>` |

### Modules

- `contract` owns the producer DTOs.
- `producer` exposes the routes and publishes the committed spec.
- `client` generates RestClient code and exposes `TransportCoverageClientAdapter`.
- `consumer` calls the adapter through its service and remote client.

This harness exercises ordinary generated DTOs. The [application samples](../README.md) show how to
expose stable application types through an adapter.

## Build and test scope

After [platform/sample setup](../README.md#repository-build-and-local-runtime-setup), from repository root:

```bash
mvn -f samples/transport-coverage/pom.xml clean verify
```

This runs producer snapshot generation, generated client/consumer compilation and the consumer's
`TransportHttpIT`. Maven Failsafe runs the same test during the full sample `verify` in CI.
The test launches the packaged producer in a separate JVM, starts the real consumer application
and calls its HTTP endpoints through the generated RestClient. Both servers bind to loopback and
let the OS assign their ports. The test stops them after the suite.

The three cases assert multipart file details and JSON metadata, binary content type and bytes,
and form values including characters that require URL encoding. Review any producer spec drift.
The producer's separate `TransportControllerIT` uses MockMvc to check request binding directly.
To run those checks independently:

```bash
mvn -f samples/pom.xml -pl transport-coverage/producer -am \
  -Dtest=TransportControllerIT -Dsurefire.failIfNoSpecifiedTests=false test
```

## Run both applications

After [installing the sample artifacts](../README.md#repository-build-and-local-runtime-setup),
use separate terminals from this directory:

```bash
mvn -f producer/pom.xml spring-boot:run
```

```bash
mvn -f consumer/pom.xml spring-boot:run
```

Producer: `http://localhost:8078/transport-coverage`; consumer:
`http://localhost:8079/transport-coverage-consumer`. Inspect producer `/v3/api-docs.yaml` or
`/swagger-ui/index.html` separately from normal HTTP responses.

<a id="probe-the-actual-transport-paths"></a>

## Test the transport endpoints

From this sample directory (which contains `README.md`), upload a real file directly to the producer:

```bash
curl -X POST http://localhost:8078/transport-coverage/transport/multipart \
  -F 'file=@README.md;type=text/plain' \
  -F 'metadata={"description":"multipart regression","category":"contract"};type=application/json'
```

The consumer endpoint creates the sample bytes/metadata and delegates the multipart request:

```bash
curl -X POST 'http://localhost:8079/transport-coverage-consumer/transport/multipart?fileName=contract.txt&description=multipart%20regression&category=contract'
curl http://localhost:8079/transport-coverage-consumer/transport/binary/sample
curl -X POST 'http://localhost:8079/transport-coverage-consumer/transport/form?name=blueprint&category=platform'
```

Compare with a direct form call:

```bash
curl -X POST http://localhost:8078/transport-coverage/transport/form \
  -H 'Content-Type: application/x-www-form-urlencoded' --data 'name=blueprint&category=platform'
```

These are interoperability probes, not a new platform transport contract. Application-owned envelope/custom-container,
request-side generic reconstruction and reactive transport scenarios remain outside this harness.
