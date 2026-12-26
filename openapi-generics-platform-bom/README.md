# openapi-generics-platform-bom

This page describes the optional bill of materials (BOM) on `main` for 1.4.0. It aligns the
application dependencies below to one platform release. Use explicit dependency versions when
following the released 1.3.0 adoption examples.

## What it manages

| Dependency | Purpose |
| --- | --- |
| `openapi-generics-contract` | Align platform-owned shared Java types |
| `openapi-generics-server-starter` | Align Spring MVC projection with those Java types |

Import the BOM in Maven `dependencyManagement` or use Gradle `platform(...)` in a configuration that
needs the shared versions. Declare the dependencies you use. A project that already selects the
desired release explicitly can keep its existing version declarations.
[Maven and Gradle examples](../docs/adoption/server-side-adoption.md#optional-align-platform-dependencies)

## What stays consumer-owned

- Boot, Springdoc, servlet/Jakarta, serialization and other application dependency versions.
- Official OpenAPI Generator and build plugin versions and ordinary generator options.

Code generation uses the [Maven parent](../openapi-generics-java-codegen-parent/README.md) or
[Gradle plugin](../openapi-generics-gradle-plugin/README.md) in the client library's build.

## Upgrade from an earlier BOM

If you previously relied on the BOM to provide a version for `springdoc-openapi-starter-common`,
declare the Springdoc version in your own dependency management or on your dependency. If you use
the Springdoc WebMVC starter, select a version for your Boot line and let that starter bring in its
matching `common` dependency. Review existing starter and contract versions when opting into their
shared release. [Compatibility and migration guidance](../docs/compatibility.md#upgrading-the-platform-bom)

MIT — [LICENSE](../LICENSE).
