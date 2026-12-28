# SafeLedger

> **Archived design study.** The design is complete and stays online. Its implementation tasks were not built. Active work on
> payment correctness, in Go and Java, continues in
> [payment-runtime-lab](https://github.com/nirmata78/payment-runtime-lab).

**A reference design for keeping a synchronous payment path correct and available when the wallet
it depends on is slow, down, or shared with legacy debiters.**

A till calls Transaction Service, and Transaction Service needs Wallet Service to approve or decline.
The design has two phases:

| | Phase 1 (now, existing API) | Phase 2 (long term, proposed API) |
|---|---|---|
| Decision | Funds-checked **debit** is the authorisation | Atomic **hold** is the authorisation |
| Settlement | Already settled | Asynchronous **capture** |
| Cancel | Compensating credit | Release |
| Wallet down | Fast retryable decline (stand-in available, off) | same |
| Switch | — | Account-cohort rollout with kill switch |

Start here:

1. [Problem statement](problem-statement.md): the race, the outage, and the constraints
2. [PRD](prd.md): requirements, assumptions, and the questions log (no open questions)
3. [Architecture](architecture.md): sequences, state machine, resilience numbers
4. [ADRs](adr/index.md): the decisions and their alternatives
5. [Roadmap](roadmap.md): milestones, dependency graph, and links to the task issues
6. API: [Transaction v1](api/transaction-service.md) · [Wallet v1](api/wallet-service-v1.md) · [Wallet v2 proposal](api/wallet-service-v2.md)
