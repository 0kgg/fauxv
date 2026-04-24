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

## ADR-003: Rust runtime verification deferred (root cause: SmartAppControl)

- **Decision.** Ship `rust/Cargo.toml` + `rust/src/main.rs` + `rust/README.md` as specified in plan §T2. Leave the "当該ディレクトリで単一コマンドで起動できる" DoD box unchecked for Rust in this phase. Follow-up requires disabling Smart App Control (or using a different machine / WSL / container).
- **Why.** After MSVC Build Tools install (done during Phase 00), linking works. The remaining blocker is Windows Smart App Control (`SmartAppControlState = On`), which blocks every newly-compiled, unsigned exe with `os error 4551`. Cargo emits each crate's `build.rs` as `target/debug/build/<crate>/build-script-build.exe` and then invokes it; those invocations are denied. Direct `& $buildScriptPath` from PowerShell fails identically, so it is not a cargo bug.
- **Why this is documented and not executed unilaterally.** Smart App Control in Windows 11 is one-way: once turned off via Settings, it cannot be re-enabled without a full Windows reset (by design). That's a material security/usability trade-off only the host owner should make. Same blocker applies to `go run` (which also compiles to a fresh temp exe each invocation) — see "Go — works but SAC is flaky" in [`00-dev-log.md`](00-dev-log.md). Kotlin is unaffected because JVM code runs inside the signed `java.exe` launcher, not as freshly-emitted exes.
- **Alternatives considered.**
  - (a) Turn off Smart App Control in Windows Settings. Tenable but irreversible without a Windows reset. Recommended if the host is primarily a dev machine.
  - (b) Build inside WSL2. Works around SAC entirely since WSL runs a Linux userland under a different policy. Requires a separate Rust install in WSL.
  - (c) Cross-compile target to something that doesn't run a build.rs locally. Doesn't exist — build scripts always compile and run for the host platform, regardless of target.
  - (d) Ship pre-built artefact in the repo. Rejected — not a reproducible demo.
  - (e) Rewrite the demo with zero external crates. Rejected — plan §T2 pins indicatif, and even a bare binary would still be a freshly-emitted unsigned exe subject to SAC.

## ADR-002: npm instead of pnpm for TypeScript

- **Decision.** Use `npm` for the `typescript/` package. `package.json` omits the `packageManager` field.
- **Why.** `pnpm` not installed on the host; plan §12-3 explicitly allows npm as a fallback. Omitting `packageManager` lets any of npm/pnpm/yarn drive the project without Corepack friction.
- **Alternatives considered.**
  - Pin `"packageManager": "npm@11.9.0"`. Rejected — overly prescriptive for a demo repo; a contributor on a different minor would hit a spurious warning.
  - `npx pnpm` on the fly. Rejected — extra indirection for no gain.
