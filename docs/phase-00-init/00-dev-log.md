# Phase 00 — dev log

Append-only. Library choices, color/timing tweaks, environment gotchas.

## 2026-04-24

### Environment setup

- Claude Code machine at kickoff had: Python 3.13.9 + uv 0.11.7, Node.js 24.14.0 + npm 11.9.0, Git 2.53. **Missing**: Rust, Go, Kotlin, Gradle, JDK.
- User ran `winget install Rustlang.Rustup` and `winget install GoLang.Go` to cover Rust and Go.
- Kotlin+Gradle+JDK not installed on this box. Decision recorded in [`00-decisions.md`](00-decisions.md#adr-001-kotlin-runtime-verification-deferred): ship Kotlin sources + `build.gradle.kts` as planned, but defer the `./gradlew run` verification until after a JDK/Gradle setup session.
- `pnpm` not installed; using `npm` (plan §12-3 allows this). `package.json` omits the `packageManager` field to avoid pinning to pnpm.

### Implementation order

Per user instruction: Python → TypeScript → Rust → Go, each with a live smoke test in the terminal before moving on. Kotlin last, files-only.
