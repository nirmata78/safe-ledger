# Architecture Decision Records

Format: [MADR-lite](https://adr.github.io/madr/). An ADR is immutable once **Accepted**. To change a
decision, write a new ADR that supersedes the old one.

| ADR | Title | Status |
|---|---|---|
| [0001](0001-debit-as-authorisation.md) | Phase 1: debit-as-authorisation on the existing wallet API | Accepted |
| [0002](0002-never-queue-the-decision.md) | Never queue the decision; fast retryable decline; stand-in built but off | Accepted |
| [0003](0003-propose-hold-capture-api.md) | Phase 2: propose a hold/capture API to the Wallet team | Accepted (our side). Wallet delivery is assumption A9 |
| [0004](0004-postgres-work-queue.md) | Postgres-only: local ledger, SKIP LOCKED work queue, outbox | Accepted |
| [0005](0005-cohort-cutover.md) | Cut over per account cohort, with kill switch and per-payment mode | Accepted |
| [0006](0006-monorepo-contract-first.md) | Monorepo, contract-first, single version policy | Accepted |
| [0007](0007-deadline-timeouts-retries.md) | Deadline budget, timeouts and retries (resolves OQ-1) | Accepted |
| [0008](0008-settle-window-and-compensation.md) | Settle window, compensation from wallet truth, work-queue policy (resolves OQ-2) | Accepted |
| [0009](0009-stand-in-parameters.md) | Stand-in policy, parameters and governance (resolves OQ-3) | Accepted |
| [0010](0010-idempotency-key-retention.md) | Idempotency key retention and expiry (resolves OQ-4) | Accepted |
| [0011](0011-outbox-events-without-relay.md) | Outbox event catalogue, no relay yet (resolves OQ-5) | Accepted |
| [0012](0012-runtime-switches.md) | Runtime switches stored in Postgres | Accepted |
| [0013](0013-issues-as-task-specs.md) | GitHub issues are the task specifications | Accepted |
