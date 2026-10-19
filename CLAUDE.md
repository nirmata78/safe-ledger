# CLAUDE.md

@AGENTS.md

## Claude Code specifics
- Start each session by reading the task card in `docs/roadmap.md` for the task you were given, then
  the sections of `docs/architecture.md` it references.
- Run `./gradlew presubmit` before declaring a task done. Report skipped Docker tests explicitly.
- Prefer editing existing files and following existing patterns. Do not add dependencies outside
  `gradle/libs.versions.toml`.
- Do not push, open PRs, or change GitHub settings unless asked.
- When a task reveals that a PRD assumption (A1–A7) or open question (OQ-x) has changed, update
  `docs/prd.md` in the same change.
