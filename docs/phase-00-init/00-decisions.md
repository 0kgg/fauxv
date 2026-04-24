# Phase 00 — decisions (ADR-style)

Each entry records a judgement call made during implementation. Plan §12 lists the pre-declared ambiguous points; deviations from defaults there land here.

Format per entry: **Decision → Why → Alternatives considered.**

---

## ADR-001: Kotlin runtime verification deferred

> **Status: Resolved 2026-04-24.** User installed Temurin 21 + Gradle 9.4.1 mid-phase; verification completed on Windows. Follow-up adjustments (toolchain bumped to 21, UTF-8 stdout wrapper added, Gradle wrapper committed) recorded in [`00-dev-log.md` "Kotlin — verification pass"](00-dev-log.md).

- **Decision.** Ship Kotlin sources, `build.gradle.kts`, and a README in `kotlin/` as specified in plan §T5. Do **not** run `./gradlew run` in this session. Mark the Kotlin DoD box "当該ディレクトリで単一コマンドで起動できる" as unverified in this phase; record the gap so the first follow-up session can pick it up.
- **Why.** The Claude Code host has no JDK / Gradle / Kotlin toolchain installed. Installing the full JVM stack via winget (Eclipse Adoptium + Gradle, plus a Gradle wrapper bootstrap that downloads the Kotlin compiler on first run) would consume a lot of time and bandwidth for a demo that the user is not yet ready to verify on this machine.
- **Alternatives considered.**
  - (a) Install JDK + Gradle via winget now and run the demo. Rejected — user explicitly scoped this session to Python/TS/Rust/Go verification, Kotlin deferred.
  - (b) Use `kotlinc -script` directly to avoid Gradle. Rejected — would diverge from plan §T5 which specifies Gradle-with-Kotlin-DSL, and makes mordant dependency resolution awkward.
  - (c) Skip Kotlin entirely. Rejected — plan explicitly lists 5 languages; the spec only relaxes *verification*, not *shipping files*.

## ADR-005: Raise `go` directive to 1.24 to satisfy pterm

- **Decision.** Set `go 1.24.0` in `go/go.mod`. On hosts with Go ≥ 1.21 but < 1.24 (e.g. Ubuntu 24.04's apt-packaged Go 1.22.2), the Go toolchain manager auto-downloads a matching toolchain and builds transparently.
- **Why.** `pterm` v0.12.83's own `go.mod` declares `go 1.24`, so any downstream must offer 1.24 to link pterm. WSL Ubuntu 24.04 ships Go 1.22.2 by default and `go build` refuses with a module-version mismatch. Since Go 1.21 the `GOTOOLCHAIN` default is `auto`, which downloads a newer toolchain whenever the `go` directive in go.mod exceeds the local version — that makes the naked `go 1.24.0` line sufficient, no separate `toolchain` directive needed. This is also the normalized form `go mod tidy` converges on, so it survives routine maintenance.
- **Alternatives considered.**
  - (a) Keep `go 1.22` + add `toolchain go1.24.0` directive. Initial call; functionally equivalent for build behaviour, but `go mod tidy` collapses the pair back to `go 1.24.0` on machines where the local toolchain is already ≥ 1.24 — so keeping the split form fights the tooling. Dropped in favour of the normalized form.
  - (b) Downgrade pterm to a version that doesn't require 1.24. Rejected — loses features and pins us to a stale release.
  - (c) Ask users to install Go 1.24 via their distro / snap / gvm. Rejected — that's exactly the sort of friction Go's toolchain auto-download exists to remove.

## ADR-004: Rust and Go verified on WSL2 (Ubuntu), not native Windows

> **Status: Resolved 2026-04-24.** Rust ✅ and Go ✅ both verified on WSL2 Ubuntu. Go needed a `go` directive bump to 1.24 ([ADR-005](#adr-005-raise-go-directive-to-124-to-satisfy-pterm)).

- **Decision.** Runtime verification (`cargo run` for Rust, `go run .` for Go) is performed on WSL2 Ubuntu, not on the native Windows host. The source tree, `Cargo.toml`, `Cargo.lock`, `go.mod`, `go.sum`, and the READMEs remain platform-neutral so the same code builds on Windows (once Smart App Control is resolved) and on Linux / WSL without any edits.
- **Why.** Windows Smart App Control is `On` on the host and cannot be selectively whitelisted — every newly-compiled unsigned exe trips `os error 4551` (see [ADR-003](#adr-003-rust-runtime-verification-deferred-root-cause-smartappcontrol)). Disabling SAC is irreversible without a full Windows reset, which is a bigger security trade-off than this hobby repo warrants. WSL2 runs under a separate Linux kernel and is exempt from SAC, so `cargo run` and `go run .` work there without fighting the policy. The demo output (braille spinner, ANSI colours) is terminal-only and renders identically under Windows Terminal when WSL is attached, so the visual DoD is unchanged.
- **Kept WSL-friendly.** `go.mod` is pinned back to `go 1.22` (plan §3 baseline) instead of the `go 1.24.0` that `go mod tidy` picked up from this host's Go 1.26 install — older Go in a fresh Ubuntu still works. Rust's `Cargo.lock` carries Windows-only crate entries (`windows_x86_64_msvc`, etc.) but those are `cfg(target_os = "windows")`-gated and cargo simply skips them on Linux. No Windows-only std APIs in either source.
- **Alternatives considered.**
  - (a) Disable SAC and verify natively. Rejected — see ADR-003. Irreversible.
  - (b) Use a Docker container on Windows instead of WSL2. Equivalent isolation-wise; WSL2 picked because it has lower setup overhead for a one-shot verification run and user already has it.
  - (c) Verify on a different machine entirely. Possible but asks more of the user; WSL is already local.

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
