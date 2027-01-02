# cedar-config-library

[![CI](https://github.com/metadatacenter/cedar-config-library/actions/workflows/ci.yml/badge.svg?branch=develop)](https://github.com/metadatacenter/cedar-config-library/actions/workflows/ci.yml)

Shared configuration loader, environment variable definitions, and runtime policy models for CEDAR Java services.

## Terminology refresh policy

`CedarConfig.getTerminologyPolicy()` loads [cedar-terminology.yml](src/main/resources/cedar-terminology.yml)
alongside `cedar-main.yml` and `cedar-search.json`. Credentials and local store routing remain in
`cedar-main.yml`. The policy separates release checks, staging and explicit approval. No scheduler, downloads or catalog
changes run when this configuration loads. The packaged policy disables checks globally.

To supply a partial YAML file, start the terminology JVM with
`-Dcedar.config.terminology.policyFile=/absolute/path/to/cedar-terminology.yml`.
Only that JVM needs access to the file. Restart it to pick up changes. A missing file at an
explicitly configured path, unknown setting or invalid interval fails startup.

```yaml
refresh:
  maxConcurrentChecks: 2
providers:
  bioportal:
    pollEvery: 2d
ontologyOverrides:
  NCIT:
    pollEvery: 12h
  AAT:
    enabled: false
```

The file overrides only the supplied keys. Individual JVM properties such as
`-Dcedar.termPolicy.refresh.maxConcurrentChecks=1` take precedence over both files.
Use exact catalog provider IDs and acronyms. The loader can validate the shape of a rule
without a catalog, so check the spelling of those IDs separately.

Call `policy.scheduleFor("bioportal", "NCIT")` to resolve a source. Each ontology setting
inherits from the provider and then the global default. Global `refresh.enabled: false` always
wins. In this example NCIT has a 12-hour interval and remains disabled. `refresh.checkEvery`
is the interval for inspecting which sources are due, while `pollEvery` is the interval between
upstream checks for a source. Durations accept units such as `5m`, `24h` and `7d`.
The concurrency range of 1–4 matches the existing freshness audit.

The native launcher passes a sibling `cedar-terminology.yml` next to the configured catalog
to the terminology server when present. An explicit policy path takes precedence.
`ingestion.enabled` additionally requires a trusted worker classpath file. It enables isolated
staging. Only an exact per-source ID in `ingestion.approvals` can publish a validated candidate
on startup. See the [terminology runbook](https://github.com/metadatacenter/cedar-development/blob/develop/ops/TERMINOLOGY-RUNBOOK.md#server-managed-release-checks)
for the two opt-ins, release checks and local lifecycle test.

## Development

Requires Java 21. From a configured CEDAR workspace, build with `cedarcli build libraries` (or
`cedarcli build java`), or run `./mvnw verify` directly after installing `cedar-parent`.

Setup, build, test, and dependency instructions are maintained in the
[CEDAR backend runbook](https://github.com/metadatacenter/cedar-development/blob/develop/ops/BACKEND-RUNBOOK.md).

## Questions

If you have questions about this repository, please subscribe to the [CEDAR Developer Support
mailing list](https://mailman.stanford.edu/mailman/listinfo/cedar-developers).
After subscribing, send messages to cedar-developers at lists.stanford.edu.
