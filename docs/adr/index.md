# Architecture Decision Records

Format: [MADR-lite](https://adr.github.io/madr/). An ADR is immutable once **Accepted**. To change a
decision, write a new ADR that supersedes the old one.

| ADR | Title | Status |
|---|---|---|
| [0001](0001-debit-as-authorisation.md) | Phase 1: debit-as-authorisation on the existing wallet API | Accepted |
| [0002](0002-never-queue-the-decision.md) | Never queue the decision; fast retryable decline; stand-in built but off | Accepted |
| [0003](0003-propose-hold-capture-api.md) | Phase 2: propose a hold/capture API to the Wallet team | Proposed (awaiting Wallet team) |
| [0004](0004-postgres-work-queue.md) | Postgres-only: local ledger, SKIP LOCKED work queue, outbox | Accepted |
| [0005](0005-cohort-cutover.md) | Cut over per account cohort, with kill switch and per-payment mode | Accepted |
| [0006](0006-monorepo-contract-first.md) | Monorepo, contract-first, single version policy | Accepted |
