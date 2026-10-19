# Roadmap and task cards

Each task is sized for **one Claude Code session (≤ 30 min)**: a single PR that leaves `main` green.
Tasks within a milestone are ordered, and later tasks build on earlier ones. Start a session with:

> *Implement task M1-T1 from docs/roadmap.md. Follow AGENTS.md.*

**M0, the baseline, is done:** the monorepo skeleton, contracts, wallet stub, schema, docs, CI and
Pages, `DecisionModeRouter`, and a green `./gradlew build`.

## Definition of done (every task)
- `./gradlew presubmit` is green: Spotless, compile, unit tests, and Testcontainers ITs.
- Contract changes go into `api/**` first and code second. The stub is updated in the same PR.
- New behaviour has a test named after the requirement it proves (`FR-x` / `NFR-x` in the display name).
- Docs touched if behaviour changed (architecture, PRD, or a new ADR). Close the `TODO(Mx-Ty)` markers.

---

## Milestone 1: Phase 1, correct and resilient on the existing wallet API

**Exit criteria:** a till can pay, be declined, and reverse. The wallet's slow, down and ambiguous modes
produce fast, correct responses, and no money is lost or doubled.

### M1-T1 · Local ledger repositories and inbound idempotency gate
- **Goal:** FR-2. INSERT-first idempotency with fingerprint, in-flight and replay semantics.
- **Scope:** `adapter/out/persistence` (JdbcClient repositories for `idempotency_key`, `payment`,
  `outbox`). An `IdempotencyGate` in `application` that canonicalises JSON for the sha256 fingerprint.
  Map `422`/`409` to RFC 9457 problems via a `@RestControllerAdvice`.
- **Tests:** same key and same body → stored response plus `Idempotent-Replayed: true`. Same key and
  different body → 422. Two concurrent first attempts → exactly one executes and the other gets 409
  (use a `CountDownLatch`). Key expiry.
- **Out of scope:** wallet calls. Stub the decision with a fake strategy.

### M1-T2 · Wallet v1 client: transport, deadlines, outcome classification, resilience
- **Goal:** NFR-1–4. Implement `WalletV1Client` in `libs/wallet-client` with Spring `RestClient` (JDK
  HttpClient). Set the per-request timeout to `deadline.capAt(limit)`. Classify each response:
  201 → Success; `DUPLICATE_REFERENCE` → Success (fetch or return the original id); NSF, 404 and 423 →
  Rejected; 503, connection refused, or deadline already spent → Unavailable; read timeout after send →
  **Ambiguous**.
- **Resilience:** in the service's `adapter/out/wallet`, wrap the client with the Resilience4j breaker
  `wallet` (business rejections are not recorded as failures) and the bulkheads `wallet-decision` /
  `wallet-async`. Breaker open or bulkhead full → `Unavailable`.
- **Tests:** a WireMock **container** (`GenericContainer("wiremock/wiremock:3.13.2")`) mounting
  `stubs/wallet-wiremock/mappings`, so tests use the same stubs as compose. Cover every account prefix
  (OK, NSF, DUP, BLOCKED, DOWN, SLOW, LOST, unknown). SLOW must return Ambiguous in ≤ 800 ms. A slow-call
  storm opens the breaker.

### M1-T3 · Authorise use case and DirectDebitStrategy (`POST /v1/payments` end to end)
- **Goal:** FR-1, 3, 4, 5, 6.
- **Flow:** gate → persist `PENDING` (mode from `DecisionModeRouter`) → `strategy.decide(deadline)` →
  in **one transaction**: state + decision + outbox (+ `work_item RESOLVE_UNKNOWN` when unresolved) →
  `201`. Honour `Request-Deadline-Ms`.
- **Ambiguous path:** look up by reference within the remaining budget. Found → APPROVED. Otherwise
  DECLINED `WALLET_TIMEOUT`, retryable, state `REVERSAL_PENDING`.
- **Tests (IT, Postgres + WireMock containers):** one test per account prefix, asserting HTTP body,
  DB state and outbox row. The whole call stays under 2.4 s for SLOW and LOST.

### M1-T4 · Reversals, payment read, work-queue workers
- **Goal:** FR-7, 8, 9, 10, plus the worker half of FR-5.
- **Scope:** `GET /v1/payments/{id}`. `POST /v1/reversals` with all four original-state cases, plus a
  tombstone and `pg_advisory_xact_lock(hashtext(key))` shared with payment intake. A `WorkQueue`
  (claim with `FOR UPDATE SKIP LOCKED`, backoff with full jitter, max attempts → `DEAD`). Workers
  `RESOLVE_UNKNOWN` (wait T_settle, look up, then credit or close) and `REVERSE` (credit
  `reference=rev-{paymentId}`). `@Scheduled` polling on virtual threads using the `wallet-async`
  bulkhead.
- **Tests:** reversal before original → late original declined `REVERSED_BEFORE_AUTHORISATION`.
  Reversal of APPROVED → exactly one credit, even when the worker crashes and reruns. LOST → closes
  without a credit. Two workers never claim the same item.

---

## Milestone 2: Operate it (policy, observability, failure-mode proof)

**Exit criteria:** on-call can tell a wallet outage from customer behaviour, orphaned money is visible,
and every failure mode in the matrix is an automated test.

### M2-T1 · Degradation policy and stand-in (built, disabled)
- **Goal:** FR-14, FR-15, ADR-0002. A table-driven `DegradationPolicy` (input: breaker state, amount,
  account standing, exposure; output: action). `StandInExposure` tracking (a new Flyway migration, with
  per-account and global caps checked atomically). Stand-in approvals are persisted as
  `decision_mode=STAND_IN` and enqueue `work_item POST_STANDIN_DEBIT` for reconciliation after
  recovery.
- **Tests:** a parameterised table test of the policy. With the default config, stand-in never
  approves. With it enabled, the caps are enforced under concurrency, and the kill switch disables it
  immediately.

### M2-T2 · Observability and reconciler
- **Goal:** NFR-8 and PRD §8. Micrometer metrics from architecture §12 (SLI timer
  `safeledger.payments.decided`, decline reasons, open-state gauges with oldest age, work-queue depth,
  age and DEAD, breaker time open, stand-in exposure). Reconciler job: rows that are open too long →
  re-query the wallet → resolve or **publish drift**.
- **Deliverables:** `deploy/observability/` with Prometheus alert rules (multi-window burn rate on the
  SLI, orphans older than 15 min, DEAD > 0, breaker open longer than 2 min). `docs/operations.md`
  runbook sections filled in.
- **Tests:** metrics are emitted for each outcome. The reconciler reports drift for a stub that
  disagrees.

### M2-T3 · Failure-mode test suite
- **Goal:** prove the fault matrix in [testing.md](testing.md). WireMock fault injection (delays,
  `CONNECTION_RESET_BY_PEER`, 50/50 flapping scenario) plus the **concurrency regression**: two
  concurrent payments on one account that can only fund one → exactly one APPROVED. For this, add a
  stateful stub scenario `ACC-ONE-*` (first debit 201, then NSF).
- **Also:** a k6 smoke script under `tools/load/` (200 rps, wallet SLOW) asserting the SLI and that pool
  saturation stays bounded.

---

## Milestone 3: Phase 2, hold/capture and cutover

**Precondition:** the Wallet team accepts ADR-0003. Until then, M3 can be built entirely against the
stub, which proves our side is ready.

### M3-T1 · Wallet v2 client and HoldCaptureStrategy
- **Goal:** FR-11. `WalletV2Client` (same classification rules; idempotency keys `hold:`, `capture:`,
  `release:{paymentId}`). `HoldCaptureStrategy.decide`: a hold decides the payment. Ambiguous → look up
  by reference. On approval, persist `HELD`, `hold_id`, the **wallet's** `expiresAt`, and enqueue
  `CAPTURE`.
- **Tests:** a container IT for each v2 stub behaviour. A missing `Idempotency-Key` is impossible by
  construction (the stub returns 400 if it ever happens).

### M3-T2 · Capture and release workers, hold reaper
- **Goal:** FR-10 (P2), FR-13. `CAPTURE` worker (HELD → CAPTURING → CAPTURED). `RELEASE` for reversals
  of HELD payments. Reversal of a CAPTURED payment → compensating credit through v1. A hold reaper for
  holds past `expiresAt` → `GET /holds/{id}` → resolve. A startup check fails fast unless
  `hold TTL > capture retry window + reaper period`. `HOLD_NOT_ACTIVE` on capture → alert and DEAD,
  never a silent re-debit.
- **Tests:** a lost capture response → exactly one capture. Reversal while CAPTURING. An expired hold is
  reaped.

### M3-T3 · Cutover wiring and runbook
- **Goal:** FR-12, ADR-0005. Workers and the reconciler dispatch on the persisted `decision_mode`.
  Rollout properties are reloadable (`@RefreshScope`-free: read on each request from
  `SafeLedgerProperties` behind an `AtomicReference`, updated through an actuator endpoint or config
  reload). The rollout percentage is reported per mode in metrics.
- **Tests:** a mixed-mode IT at 50 %, then the kill switch flipped mid-flight. In-flight HOLD_CAPTURE
  payments still capture and new ones are DIRECT_DEBIT. Decline-rate parity between cohorts on the stub.
- **Docs:** cutover runbook in `docs/operations.md`. Update ADR-0003 status.

---

## Deferred (not scheduled)
- Outbox relay to Kafka (Debezium or a polling publisher), when a consumer exists (OQ-5).
- Risk/fraud dependency, using the same primitives with its own bulkhead and breaker.
- Adaptive concurrency limits instead of a fixed bulkhead size.
- Archival of `DONE` work items and expired idempotency keys.

## Compressed alternative
If you prefer fewer, longer sessions, run each **milestone as one session** (about 90 min each). Expect
to split M1 anyway: M1-T3 and M1-T4 carry the most edge cases.
