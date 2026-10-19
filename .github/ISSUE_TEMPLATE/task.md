---
name: Task (one agent session)
about: A ≤ 30-minute, single-PR task specified for humans and AI agents (ADR-0013)
title: "Mx-Ty · <imperative title>"
labels: ["task"]
---

> **Task spec for humans and agents** (ADR-0013). Precedence: `AGENTS.md` invariants > ADRs > this issue > docs prose.
> **Agents:** read `AGENTS.md`, this issue, and the linked ADRs. If anything here is ambiguous or contradicts the repo, **stop and comment on this issue** with a proposed resolution. Do not guess, and do not widen the scope.

```yaml
task: Mx-Ty
title: "<title>"
milestone: Mx
size: 30m  # one agent session
depends_on: []          # task ids; also add GitHub "blocked by" links
blocks: []
requirements: []        # FR-x / NFR-x / G-x from docs/prd.md
adrs: []                # ADR-nnnn
fault_matrix: []        # F-x from docs/testing.md
contract_change: false
migration: none         # or V{n}__description.sql
closes_todos: []
touches:
  - <path>
verify: ./gradlew presubmit
```

## Context
<why this task exists; which docs sections to read>

## Decisions already made (do not re-open in this task)
1. <precise, testable decision, with names of classes, properties, SQL, status codes>

## Scope
- <what to build>

## Out of scope
- <what not to build, with the task that does it>

## Acceptance criteria
Each AC is proven by a test whose `@DisplayName` starts with the AC id and a requirement id.

- [ ] **AC-1** Given … when … then … · test: `<TestClass>`

## Dependencies
**Blocked by** (all must be closed before starting):
- [ ] #n Mx-Ty · <title>

**Blocks:**
- #n Mx-Ty · <title>

## Definition of done
- [ ] `./gradlew presubmit` green. The PR states that the Docker-based ITs **ran**, not skipped
- [ ] All acceptance criteria are checked, each backed by the named test
- [ ] If behaviour diverges from an ADR or a PRD assumption: a new ADR or a PRD update in the same PR (never silently)
- [ ] No dependency or version outside `gradle/libs.versions.toml`. Generated code is not committed
- [ ] PR title `Mx-Ty: <imperative summary>`, body contains `Closes #n`, one task per PR
