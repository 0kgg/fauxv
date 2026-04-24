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

### Rust — linker yak shave (root cause: SmartAppControl On)

- `winget install Rustlang.Rustup` gave us `cargo 1.95.0` / `rustc 1.95.0` with `stable-x86_64-pc-windows-msvc` as the default toolchain, which expects MSVC's `link.exe`.
- Visual Studio Build Tools were initially absent (no `cl.exe`, no `link.exe` under `Program Files*`), so linking failed. Compounding that: Git Bash exposes `/usr/bin/link` (GNU coreutils) on `PATH`, which rustc picked up ahead of any MSVC linker and failed with `extra operand`.
- Fell back to `stable-x86_64-pc-windows-gnu` toolchain via `rustup toolchain install` — installed fine, but Windows Smart App Control blocked `rustc.exe` from it (`os error 4551`).
- **Follow-up attempt:** user installed Visual Studio Build Tools 2022 (now at `C:\Program Files (x86)\Microsoft Visual Studio\2022\BuildTools`) and re-launched Claude Code from Developer PowerShell. `cl.exe` and `link.exe` now resolve correctly after sourcing `vcvars64.bat` and putting cargo's bin dir ahead of `/usr/bin` on `PATH`. Compilation proceeds — `windows_x86_64_msvc`, `libc`, `portable-atomic` all start building.
- **Remaining blocker:** cargo compiles each crate's `build.rs` into `target/debug/build/<crate>/build-script-build.exe` and then invokes it; Smart App Control blocks these newly-emitted, unsigned exes with `os error 4551`. Confirmed via `Get-MpComputerStatus` that `SmartAppControlState` is `On`. Direct invocation of the same exe also fails, so this is not a cargo bug — it's the Windows policy.
- Smart App Control in Windows 11 is **one-way**: it can only be turned off through Settings → Windows Security → App & Browser Control, and once off it cannot be re-enabled without a full Windows reset. So this is a non-trivial decision for the user; documented in [ADR-003](00-decisions.md#adr-003-rust-runtime-verification-deferred) rather than toggled unilaterally.

### Go — works but SAC is flaky

- First `go run .` completed cleanly on this host; the emitted output matched spec (braille spinner, `✓ Resolved ...`, `+ name==version` list). Output captured in session log as evidence of correctness.
- Subsequent runs intermittently fail with `fork/exec ... An Application Control policy has blocked this file` because `go run` writes a fresh exe under `%TEMP%\go-build*\` each time and Smart App Control blocks new unsigned exes. `go build -o fauxv.exe . && ./fauxv.exe` hits the same wall. This is a Windows policy issue, not a Go issue — the code is correct.
- No change needed to the Go source; user can re-verify on a machine where SAC is off or after whitelisting the project directory.

### Python — Windows gotchas

Hit two failure modes on first run — worth recording for future ports of this demo:

1. **`uv run fauxv` failed with `os error 4551` ("アプリケーション制御ポリシーによってこのファイルがブロックされました")**. Windows Application Control (Smart App Control / WDAC) blocks the generated `fauxv.exe` console script in `.venv/Scripts/` because it's an unsigned executable newly written to disk. Workaround: added `src/fauxv/__main__.py` and document `uv run python -m fauxv` as the primary launch command (module invocation doesn't need an exe). The `[project.scripts]` entry is kept for environments where the policy isn't enforced.
2. **`UnicodeEncodeError: 'cp932' codec can't encode character '\u2713'`** when stdout is piped (non-TTY). Rich falls back to a legacy Windows renderer that uses `sys.stdout.encoding` (cp932 on this JP machine), which can't encode `✓`. Fix: `sys.stdout.reconfigure(encoding="utf-8", errors="replace")` at the top of `main.py`. Interactive runs with rich's TTY-detection path aren't affected, but reconfiguring stdout makes `uv run python -m fauxv | less` etc. safe too.
