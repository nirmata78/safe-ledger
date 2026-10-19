# CLAUDE.md

@AGENTS.md

## Claude Code specifics
- Start each session with `gh issue view <n>` for the task you were given (see "Working from a task
  issue" in AGENTS.md), then the ADRs it links and the `docs/architecture.md` sections it references.
- Run `./gradlew presubmit` before declaring a task done. Report skipped Docker tests explicitly.
- Prefer editing existing files and following existing patterns. Do not add dependencies outside
  `gradle/libs.versions.toml`.
- Do not push, open PRs, or change GitHub settings unless asked.
- When a task reveals that a PRD assumption (A1–A15) or a resolved question (OQ-x) has changed, update
  `docs/prd.md` in the same change.
