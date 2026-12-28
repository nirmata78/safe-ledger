# SafeLedger

> **Archived design study.** This repo is complete as a design and stays online with its
> [docs site](https://nirmata78.github.io/safe-ledger/). Its implementation tasks were not built. Active work on
> payment correctness, in Go and Java, continues in
> [payment-runtime-lab](https://github.com/nirmata78/payment-runtime-lab).

Reference design and implementation baseline for a **Transaction Service that stays correct and
available when the external Wallet Service is slow, down, or shared with legacy debiters**. The callers
are synchronous: a person standing at a till.

- **Phase 1 (now):** the existing wallet's funds-checked debit *is* the authorisation. Around it:
  deadlines, bulkheads, a slow-call breaker, idempotency, a fast retryable decline, and automatic
  reversal of ambiguous outcomes.
- **Phase 2 (long term):** a hold/capture API proposed to the Wallet team, adopted by account cohort
  with a kill switch.

📖 **Docs:** https://nirmata78.github.io/safe-ledger/ ([problem](docs/problem-statement.md) ·
[PRD](docs/prd.md) · [architecture](docs/architecture.md) · [ADRs](docs/adr/index.md) ·
[roadmap](docs/roadmap.md))

## Stack
Java 25 · Spring Boot 4.1 · Gradle 9 (Kotlin DSL, convention plugins, version catalog) · OpenAPI 3
(contract-first, openapi-generator) · Resilience4j · Postgres 17 + Flyway · WireMock 3 ·
Testcontainers 2 · Docker Compose · MkDocs Material on GitHub Pages

## Quick start
```bash
./gradlew presubmit                                          # format check, build, all tests (Docker needed for ITs)
docker compose -f deploy/compose/docker-compose.yml up -d    # postgres + wallet stub
./gradlew :services:transaction-service:bootRun              # http://localhost:8080/actuator/health

# or everything in containers
./gradlew :services:transaction-service:bootJar
docker compose -f deploy/compose/docker-compose.yml --profile app up -d --build

./gradlew spotlessApply                                      # format
tools/docs-serve.sh                                          # docs at http://127.0.0.1:8000
```

## Layout
```
api/                      OpenAPI contracts (source of truth)
build-logic/              Gradle convention plugins
gradle/libs.versions.toml single version policy
libs/wallet-client/       wallet models (generated) + deadline-aware transport
services/transaction-service/
stubs/wallet-wiremock/    wallet stub, shared by compose and tests
deploy/compose/           local environment
docs/                     documentation site
```

## Status
Baseline (M0) complete, with no open questions (every one is resolved by an assumption and an ADR). The work is
[17 task issues](https://github.com/nirmata78/safe-ledger/issues?q=is%3Aissue+label%3Atask) in three milestones.
Index and dependency graph: [docs/roadmap.md](docs/roadmap.md). Ready to start: M1-T1 (#1) and M1-T2 (#2).
