---
layout: default
title: Adoption Guides
nav_order: 3
has_children: true
has_toc: false
permalink: /adoption/
---

# Adoption guides

The producer publishes the OpenAPI document. The client library generates Java bindings from
that document and packages them in a JAR. The consumer application uses the JAR as a dependency
and manages its own framework runtime.

- [Server-side adoption](server-side-adoption.md) — publish the API and preserve Java response identities.
- [Client-side adoption](client-side-adoption.md) — build and use the client library with Maven or Gradle.
- [Troubleshooting](troubleshooting.md) — diagnose projection, generation and compilation failures.
