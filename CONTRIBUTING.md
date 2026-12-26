# Contributing

Small, focused fixes are welcome. For a documentation change, edit the page and run the
[documentation checks](#documentation). For a bug fix, include a short reproduction and run the
[checks for the affected module](#choose-the-smallest-useful-check).

Use [Discussions](https://github.com/blueprint-platform/openapi-generics/discussions) for design or
adoption questions, and [Issues](https://github.com/blueprint-platform/openapi-generics/issues) for
bugs. Follow the [Code of Conduct](CODE_OF_CONDUCT.md) and report vulnerabilities privately through
[the security policy](SECURITY.md).

External contributors can submit a pull request from a focused branch. Maintainer work defaults to
`main` and direct pushes to `origin/main`. [Repository Git workflow](AGENTS.md#git-workflow)

## Choose the owning layer

| Change | Owner |
| --- | --- |
| Built-in Java contract semantics | `openapi-generics-contract` |
| MVC discovery, projection, protocol validation | `openapi-generics-server-starter` |
| Java reconstruction, optional DTO reuse and wrapper overlay | `openapi-generics-java-codegen` |
| Selected Maven toolchain/template/source lifecycle | `openapi-generics-java-codegen-parent` |
| Official Gradle plugin integration / lazy selected-task wiring | Independent `openapi-generics-gradle-plugin` build |
| Optional contract and server starter version alignment | `openapi-generics-platform-bom` |

Fix the owning source and regenerate affected outputs. Java contracts stay authoritative. OpenAPI
carries the projection, and generated wrappers bind the shared types for transport. Bring Your Own
Envelope (BYOE) selects an application-owned envelope on the producer. Bring Your Own Contract (BYOC)
is optional client DTO reuse. Upstream owns ordinary API, model and transport generation, including
the paths exercised by the samples. [Architecture overview](docs/architecture/architecture.md#architecture-overview)

## Development setup

| Work | Tools |
| --- | --- |
| Documentation | Ruby 3.3 and Bundler |
| Core Maven modules and Gradle plugin | JDK 21, Maven and the plugin's Gradle wrapper |
| Full sample suite and public quickstarts | JDK 25 LTS and the applicable build tools |

Platform artifacts target Java 17 bytecode. Use a Maven version compatible with the selected
official generator plugin. Local verification uses Maven 3.10.3, as does the public quickstart
wrapper. The repository's Gradle builds include their own wrappers.
[Build and runtime compatibility](docs/compatibility.md)

Update documentation and tests at the affected layer. Keep refactors focused on the change and follow
the repository's Java formatting standard. Existing commit prefixes include
`feature:`, `bugfix:`, `docs:`, `refactor:`, `test:` and `ci:`. Use a summary that describes the change.

## Testing

For the full product verification, run these commands in order.

```bash
# JDK 21, repository root
mvn clean install
(cd openapi-generics-gradle-plugin && ./gradlew check && ./gradlew e2eTest)
# Switch to JDK 25
mvn -f samples/pom.xml clean verify
(cd samples/gradle/customer-service && ./gradlew clean build --no-build-cache --configuration-cache)
(cd samples/gradle/customer-service && ./gradlew clean build --no-build-cache --configuration-cache)
```

The second stack build must report `Configuration cache entry reused.` and run generation, compilation
and tests after `clean`. Complete Maven installs before measuring cache reuse. Replacing the local
codegen artifact invalidates the cache inputs. Run the independent Gradle builds separately from the
Maven reactor.

Report the commands you ran and what they established. Unit checks, fixture-based TestKit, real
generation and compilation, and application HTTP tests establish different behavior. Review intentional
changes to committed OpenAPI snapshots and preserve CI drift detection. Keep generated Java, build
output and local plans out of Git.
[What each verification layer covers](docs/compatibility.md#verification-evidence)

## Choose the smallest useful check

| Change | Start with |
| --- | --- |
| README, docs, sample README | Jekyll and internal links below; the Documentation workflow also compiles the public first-client example |
| Maven contract/server/codegen | Tests and `spotless:check` in the affected module; root install before sample verification |
| Gradle runtime integration | Plugin `./gradlew check`; `e2eTest` for real generation/compile changes |
| Gradle release build tooling | Plugin `./gradlew :buildSrc:test check`; no signing credentials or upload needed |

### Documentation

With Ruby 3.3 and Bundler, run the following from the repository root.

```bash
BUNDLE_GEMFILE=docs/Gemfile bundle install
BUNDLE_GEMFILE=docs/Gemfile bundle exec jekyll build --source docs --destination _site
BUNDLE_GEMFILE=docs/Gemfile bundle exec ruby scripts/test-docs-checks.rb
BUNDLE_GEMFILE=docs/Gemfile bundle exec ruby scripts/check-docs.rb --site _site
```

The link checker reads tracked Markdown, so stage new documentation files before running it. It checks
local files/anchors and the rendered site; external URL availability is deliberately outside the gate.
The Pages workflow deploys from `main`. The Documentation workflow builds both public quickstarts
from public repositories with fresh, isolated dependency caches. The only build caches it reuses are
the Maven and Gradle wrapper distributions.
[Quickstart instructions](quickstart/README.md)

### Java formatting

For handwritten core Java, select the affected Maven module(s); for example:

```bash
mvn -pl openapi-generics-contract,openapi-generics-server-starter,openapi-generics-java-codegen spotless:check
# Apply the configured fix, then review the diff:
mvn -pl openapi-generics-contract,openapi-generics-server-starter,openapi-generics-java-codegen spotless:apply
```

The samples aggregator owns handwritten sample formatting independently of their parent chains:

```bash
mvn -N -f samples/pom.xml spotless:check
mvn -N -f samples/pom.xml spotless:apply
```

Use JDK 21+ for the configured formatter; the complete samples build uses JDK 25. Samples currently
apply that formatting during `process-sources`, so inspect source diffs after builds. The independent
Gradle plugin has **no handwritten Spotless Gradle task**: preserve its existing style and run its
checks. Embedded generated-source normalization is a separate consumer lifecycle, not a contributor
formatter command. Do not hand-edit generated Java to fix source formatting.

## Prepare a review

Lead with the change and its outcome, then give the evidence. Show a representative example for
changes to Java contracts, the OpenAPI protocol or generated sources. Explain changes to the support
boundary and distinguish current references, supported lines, minimum integration edges and negative
cases. Verify an upstream reference promotion separately from any change to an integration edge.
Keep wrapper template ownership narrow and verify the affected ordinary upstream paths.

[Architecture](docs/architecture/architecture.md) explains invariants and lifecycle separation;
[sample catalog](samples/README.md) distinguishes application examples from coverage harnesses.
By contributing, you agree that contributions use the project's [MIT license](LICENSE).
