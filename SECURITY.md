# Security Policy

Report suspected vulnerabilities privately through a
[GitHub security advisory](https://github.com/blueprint-platform/openapi-generics/security/advisories/new)
(preferred) or by [email](mailto:baris.sayli@gmail.com). Please keep vulnerability reports out of
public issues and discussions. See [what to include](#reporting-a-vulnerability).

## Supported Versions

Security fixes are provided for the latest stable release line and `main`.

| Version | Status |
|---------|--------|
| `main` | Active development |
| `1.4.x` | Supported |
| `1.3.x` | End of support |
| `1.2.x` | End of support |
| `1.1.x` | End of support |
| `1.0.x` | End of support |
| `< 1.0.0` | Not supported |

> **Note**
> Reports affecting older versions are welcome. If practical, also check the latest stable release and
> include both results if available. You can report a vulnerability before upgrading. The table
> shows which release line receives fixes. Backports to older versions are outside that commitment.

## Reporting a Vulnerability

**Please do not open a public GitHub issue for security reports.**

Use one of the following private channels:

### GitHub Security Advisory (preferred)

[Open a private report](https://github.com/blueprint-platform/openapi-generics/security/advisories/new).

### Email

[baris.sayli@gmail.com](mailto:baris.sayli@gmail.com)

Please include, where possible:

- a description of the issue
- reproduction steps or a minimal proof of concept
- affected version(s)
- any relevant environment details

## Disclosure Process

Reported vulnerabilities are reviewed as quickly as possible.

If confirmed, we will:

- assess the impact
- prepare an appropriate fix
- publish the fix in a supported release
- coordinate public disclosure when appropriate

## Scope

Report vulnerabilities that affect any of the following areas.

- OpenAPI contract projection
- generated client correctness
- contract preservation
- custom code generation
- template behavior
- vendor extension processing

This policy covers issues in generated code that originate in OpenAPI Generics templates,
code generation or contract semantics.

## Out of Scope

The following are generally outside the scope of this policy:

- vulnerabilities caused solely by third-party dependencies
- deployment or infrastructure misconfiguration
- example and sample applications
- consumer-specific application code
- generated code issues that originate from upstream OpenAPI Generator rather than OpenAPI Generics

## Questions

If you are unsure whether an issue qualifies as a security vulnerability, ask privately by email.
[baris.sayli@gmail.com](mailto:baris.sayli@gmail.com)
