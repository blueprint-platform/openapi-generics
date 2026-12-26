## What changed?

Describe the problem, the resulting behavior and the affected modules or pages. Link any related
issue or discussion. For visible changes to OpenAPI, generated sources or runtime behavior, show a
representative before-and-after example and explain any intentional output drift.

## Contract and ownership impact

Which layers change? Consider the Java contract, producer metadata, reconstruction, build integration
and documentation. Distinguish producer envelope ownership (BYOE) from optional client DTO reuse (BYOC).
Upstream owns ordinary generation and transport. Generated wrappers stay behind application adapters
as transport bindings. Explain any changes to the supported versions or integration boundaries.

## Verification

List the commands you ran and their results. Distinguish unit and fixture-based wiring tests, real
generation and compilation, snapshot checks and application HTTP tests. If a relevant check was
skipped, explain why.
[Verification commands](CONTRIBUTING.md#testing)

- [ ] Kept the change focused in the owning module and updated affected tests and documentation.
- [ ] Reviewed spec and output drift and explained intentional changes to committed sample specs. Kept generated Java and build output out of the commit.
- [ ] Preserved consumer version ownership and the distinction between supported lines, current references, minimum edges and negative cases.
