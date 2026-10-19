# AGENTS.md

Instructions for any coding agent (Claude Code, Codex, Copilot …) and for humans working in this repo.

## What this repo is
A Transaction Service that authorises till payments against an external Wallet Service. **Read
`docs/problem-statement.md` and `docs/architecture.md` before changing behaviour.** Work is planned as
**GitHub issues labelled `task`** (index and dependency graph in `docs/roadmap.md`). Implement exactly
one task per session/PR, and close its `TODO(Mx-Ty)` markers.

## Working from a task issue
1. `gh issue view <n>`. Check that every issue under **Blocked by** is closed. If one is open, stop.
2. Read the YAML manifest, then the linked ADRs. **Decisions already made** are not up for debate in
   the task. Acceptance criteria map 1:1 to tests (`@DisplayName("AC-n FR-x …")`).
3. Stay inside `touches` and the scope. If the issue is ambiguous, contradicts the repo, or needs
   something out of scope, comment on the issue with a proposed resolution and stop. Do not guess.
4. Precedence when sources disagree: the invariants below > ADRs > the issue > docs prose.
5. Open a PR titled `Mx-Ty: …` with `Closes #n`, and report presubmit results, including whether the
   Docker ITs ran.

## Commands
| Purpose | Command |
|---|---|
| Everything CI runs | `./gradlew presubmit` |
| Fast compile + unit tests | `./gradlew build -x spotlessCheck` |
| One module's tests | `./gradlew :services:transaction-service:test --tests '*Payment*'` |
| Format (required before commit) | `./gradlew spotlessApply` |
| Regenerate from contracts | `./gradlew openApiGenerateTransactionV1` (runs automatically on compile) |
| Local infra | `docker compose -f deploy/compose/docker-compose.yml up -d` |
| Docs preview | `tools/docs-serve.sh` |

Integration tests need Docker. Without Docker they are **skipped, not passed**: say so when reporting.

## Non-negotiable domain rules
1. **Never decide from a balance read.** The decision is an atomic wallet operation: debit (P1) or hold
   (P2). `getBalances` is informational only.
2. **Never queue the decision.** `POST /v1/payments` returns APPROVED or DECLINED inside the deadline.
   Only capture, release, credit and resolution jobs go to `work_item`.
3. **Ambiguous ≠ failed.** A timeout after send is `WalletOutcome.Ambiguous`. Resolve it by lookup on
   the reference, or decline as retryable and enqueue a reversal. Never assume it failed.
4. **Idempotency everywhere.** Inbound: INSERT-first on `idempotency_key`, never SELECT-then-INSERT.
   Outbound: deterministic references/keys derived from `paymentId` (`paymentId`, `rev-{id}`, `hold:{id}`,
   `capture:{id}`, `release:{id}`).
5. **One deadline.** Every downstream timeout = `deadline.capAt(limit)`. Do not add independent
   timeouts. Retry at one layer only.
6. **Money = `long` minor units + ISO currency.** Never `double`, `float`, or `BigDecimal` in the domain.
7. **State + outbox + work_item commit in one transaction.**
8. **Decision mode is persisted per payment.** Workers dispatch on the stored mode, never on current
   config.
9. Stand-in stays **disabled by default**. Never change that default in code.

## Engineering conventions
- **Contract-first.** Change `api/**/openapi.yaml` first, then regenerate. Generated code lives in
  `build/` and is never committed or edited. A wallet contract change also updates
  `stubs/wallet-wiremock/mappings` in the same PR.
- **Single version policy.** Versions only in `gradle/libs.versions.toml`. Modules never pin versions.
- **Hexagonal layout** in services: `domain` (no Spring), `application` (use cases, ports),
  `adapter.in.*`, `adapter.out.*`, `config`. Dependencies point inward.
- `libs/` must not depend on `services/`.
- google-java-format (Spotless). Match the surrounding comment density: explain *why*, not *what*.
- Tests: JUnit 5 + AssertJ. Name tests after the requirement (`FR-5 ambiguous debit is declined and
  auto-reversed`). ITs end in `IT` and use Testcontainers with `disabledWithoutDocker = true`.
- Schema changes go in a new Flyway file `V{n}__description.sql`. Never edit an applied migration.
- Decisions that change architecture get an ADR in `docs/adr/` (next free number).
- Commits: imperative mood, reference the task id (`M1-T2: classify wallet outcomes`).
- New questions become GitHub issues labelled `question`. Resolve them with a PRD assumption and an
  ADR before the dependent task starts. There are no open questions today (PRD §7).

## Where things are
`api/` contracts · `build-logic/` Gradle conventions · `libs/wallet-client` wallet transport ·
`services/transaction-service` the service · `stubs/wallet-wiremock` stub · `deploy/compose` local
env · `docs/` site (MkDocs) · `.github/workflows` CI + Pages.
