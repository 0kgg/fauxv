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

### Rust — linker yak shave (unresolved in this session)

- `winget install Rustlang.Rustup` gave us `cargo 1.95.0` / `rustc 1.95.0` with `stable-x86_64-pc-windows-msvc` as the default toolchain, which expects MSVC's `link.exe`.
- Visual Studio Build Tools are **not** installed on this host (no `cl.exe`, no `link.exe` under `Program Files*`), so linking fails. Compounding that: Git Bash exposes `/usr/bin/link` (GNU coreutils) on `PATH`, which rustc picks up ahead of any future MSVC linker and fails with `extra operand`.
- Tried switching to `stable-x86_64-pc-windows-gnu` (`rustup toolchain install`), but Windows Smart App Control / Application Control Policy blocks `rustc.exe` from the GNU toolchain with `os error 4551` — the `cargo.exe` proxy is fine but child `rustc.exe` processes get denied intermittently.
- Decided to defer Rust runtime verification (see [ADR-003](00-decisions.md#adr-003-rust-runtime-verification-deferred)) and ship the implementation unchanged. Two cleanup options for a follow-up session: install VS Build Tools + Windows SDK (canonical MSVC path, ~3 GB), or wait for SAC to settle and retry the GNU toolchain.

### Go — works but SAC is flaky

- First `go run .` completed cleanly on this host; the emitted output matched spec (braille spinner, `✓ Resolved ...`, `+ name==version` list). Output captured in session log as evidence of correctness.
- Subsequent runs intermittently fail with `fork/exec ... An Application Control policy has blocked this file` because `go run` writes a fresh exe under `%TEMP%\go-build*\` each time and Smart App Control blocks new unsigned exes. `go build -o fauxv.exe . && ./fauxv.exe` hits the same wall. This is a Windows policy issue, not a Go issue — the code is correct.
- No change needed to the Go source; user can re-verify on a machine where SAC is off or after whitelisting the project directory.

### Python — Windows gotchas

Hit two failure modes on first run — worth recording for future ports of this demo:

1. **`uv run fauxv` failed with `os error 4551` ("アプリケーション制御ポリシーによってこのファイルがブロックされました")**. Windows Application Control (Smart App Control / WDAC) blocks the generated `fauxv.exe` console script in `.venv/Scripts/` because it's an unsigned executable newly written to disk. Workaround: added `src/fauxv/__main__.py` and document `uv run python -m fauxv` as the primary launch command (module invocation doesn't need an exe). The `[project.scripts]` entry is kept for environments where the policy isn't enforced.
2. **`UnicodeEncodeError: 'cp932' codec can't encode character '\u2713'`** when stdout is piped (non-TTY). Rich falls back to a legacy Windows renderer that uses `sys.stdout.encoding` (cp932 on this JP machine), which can't encode `✓`. Fix: `sys.stdout.reconfigure(encoding="utf-8", errors="replace")` at the top of `main.py`. Interactive runs with rich's TTY-detection path aren't affected, but reconfiguring stdout makes `uv run python -m fauxv | less` etc. safe too.
