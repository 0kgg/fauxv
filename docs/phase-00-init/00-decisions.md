# Phase 00 — decisions (ADR-style)

Each entry records a judgement call made during implementation. Plan §12 lists the pre-declared ambiguous points; deviations from defaults there land here.

Format per entry: **Decision → Why → Alternatives considered.**

---

## ADR-001: Kotlin runtime verification deferred

- **Decision.** Ship Kotlin sources, `build.gradle.kts`, and a README in `kotlin/` as specified in plan §T5. Do **not** run `./gradlew run` in this session. Mark the Kotlin DoD box "当該ディレクトリで単一コマンドで起動できる" as unverified in this phase; record the gap so the first follow-up session can pick it up.
- **Why.** The Claude Code host has no JDK / Gradle / Kotlin toolchain installed. Installing the full JVM stack via winget (Eclipse Adoptium + Gradle, plus a Gradle wrapper bootstrap that downloads the Kotlin compiler on first run) would consume a lot of time and bandwidth for a demo that the user is not yet ready to verify on this machine.
- **Alternatives considered.**
  - (a) Install JDK + Gradle via winget now and run the demo. Rejected — user explicitly scoped this session to Python/TS/Rust/Go verification, Kotlin deferred.
  - (b) Use `kotlinc -script` directly to avoid Gradle. Rejected — would diverge from plan §T5 which specifies Gradle-with-Kotlin-DSL, and makes mordant dependency resolution awkward.
  - (c) Skip Kotlin entirely. Rejected — plan explicitly lists 5 languages; the spec only relaxes *verification*, not *shipping files*.

## ADR-002: npm instead of pnpm for TypeScript

- **Decision.** Use `npm` for the `typescript/` package. `package.json` omits the `packageManager` field.
- **Why.** `pnpm` not installed on the host; plan §12-3 explicitly allows npm as a fallback. Omitting `packageManager` lets any of npm/pnpm/yarn drive the project without Corepack friction.
- **Alternatives considered.**
  - Pin `"packageManager": "npm@11.9.0"`. Rejected — overly prescriptive for a demo repo; a contributor on a different minor would hit a spurious warning.
  - `npx pnpm` on the fly. Rejected — extra indirection for no gain.
