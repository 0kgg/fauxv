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

### Kotlin — verification pass

- User installed Temurin 21 (at `C:\Program Files\Eclipse Adoptium\jdk-21.0.10.7-hotspot`) and Gradle 9.4.1 via scoop (`C:\Users\okg\scoop\shims\gradle`). Claude Code's PowerShell subprocess did not inherit the updated `JAVA_HOME` / `PATH`, so verification prepended both manually per invocation — not a source-level issue.
- `gradle wrapper` generated `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.{jar,properties}` pinned to Gradle 9.4.1. The wrapper files are now committed (updates the earlier "wrapper not committed" note in the Kotlin README).
- First `./gradlew run` failed with "Cannot find a Java installation on your machine matching: {languageVersion=17}". The initial `build.gradle.kts` declared `jvmToolchain(17)` but the host only has JDK 21 and Gradle toolchain auto-provisioning isn't configured. Resolved by bumping the toolchain to `jvmToolchain(21)` — matches what's locally installed and keeps the Gradle config free of foojay / toolchain resolver plugins.
- Second run built and produced correct output structure, but braille frames and `✓` came out as `?` — classic cp932 issue on JP Windows. JDK 18+ defaults `file.encoding` to UTF-8, but `System.out` still inherits the console's active code page. Fixed by wrapping `System.out` / `System.err` in `PrintStream(..., StandardCharsets.UTF_8)` as the first lines of `main()`. Same pattern as Python's `sys.stdout.reconfigure(...)`.
- Third run rendered correctly: cyan braille frames, green-bold `✓`, green `+`, dim `==version`, all 10 packages.
- Gradle 9.4.1 prints a "Deprecated Gradle features" warning during `gradle wrapper`; traced to the Kotlin 2.0.21 JVM plugin, not our script. Recorded in the Kotlin README so it doesn't surprise future runs.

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

### WSL2 pivot for Rust/Go verification

- After installing Visual Studio Build Tools, `cargo build` reached the build-script stage and was blocked by SAC on the emitted `build-script-build.exe` (confirmed `SmartAppControlState = On` via `Get-MpComputerStatus`). Disabling SAC is one-way on Windows 11, so we pivoted to verifying on WSL2 Ubuntu instead — see [ADR-004](00-decisions.md#adr-004-rust-and-go-verified-on-wsl2-ubuntu-not-native-windows).
- Implementation files stay on the Windows side of the repo; WSL only needs to run `cargo run` / `go run .` against the same tree mounted via `/mnt/c/Hobby/fauxv/...` or a `git clone` into `$HOME`.
- Trimmed `go.mod`'s `go` directive back to `1.22` (plan §3 baseline) because `go mod tidy` on the Windows host with Go 1.26 had bumped it to `1.24.0`. WSL Ubuntu 22.04/24.04 defaults ship with older Go; keeping `1.22` avoids forcing a toolchain upgrade there.
- Rust's `Cargo.lock` keeps its Windows-specific crate entries (`windows_x86_64_msvc` etc.). They're `cfg(target_os = "windows")`-gated, so cargo on Linux just skips fetching/building them — no need to regenerate the lockfile.

### WSL verification results

- **Rust ✅.** User ran `cargo run` under WSL2; spinner held for ~1.2 s then `✓ / + / 10 packages` printed cleanly. Confirms the Windows-side compilation blockers were SAC, not code.
- **Go ✅ after toolchain bump.** First attempt on WSL Ubuntu 24.04 failed — apt Go 1.22.2 versus pterm v0.12.83's `go 1.24` requirement. First fix landed as `go 1.22` + `toolchain go1.24.0` directive pair. The subsequent user `go mod tidy` / `go build` on a 1.24+ machine normalized the pair to just `go 1.24.0`, which is semantically identical on 1.22 hosts (GOTOOLCHAIN=auto still auto-downloads the newer toolchain). ADR-005 updated to reflect the shipped `go 1.24.0` form. Demo output verified correct on WSL.

### Python — Windows gotchas

Hit two failure modes on first run — worth recording for future ports of this demo:

1. **`uv run fauxv` failed with `os error 4551` ("アプリケーション制御ポリシーによってこのファイルがブロックされました")**. Windows Application Control (Smart App Control / WDAC) blocks the generated `fauxv.exe` console script in `.venv/Scripts/` because it's an unsigned executable newly written to disk. Workaround: added `src/fauxv/__main__.py` and document `uv run python -m fauxv` as the primary launch command (module invocation doesn't need an exe). The `[project.scripts]` entry is kept for environments where the policy isn't enforced.
2. **`UnicodeEncodeError: 'cp932' codec can't encode character '\u2713'`** when stdout is piped (non-TTY). Rich falls back to a legacy Windows renderer that uses `sys.stdout.encoding` (cp932 on this JP machine), which can't encode `✓`. Fix: `sys.stdout.reconfigure(encoding="utf-8", errors="replace")` at the top of `main.py`. Interactive runs with rich's TTY-detection path aren't affected, but reconfiguring stdout makes `uv run python -m fauxv | less` etc. safe too.
