# fauxv

Multi-language **uv-like progress-screen demos**. The goal is a reference / snippet collection: the distinctive `uv sync` look — braille spinner, green `✓`, coloured package list — reimplemented in five languages so you can paste the closest one into your next project.

```
⠋ Resolving dependencies...         ← cyan spinner, ~1.2 s
✓ Resolved 10 packages in 1.23s     ← bold-green ✓, dim elapsed
Downloaded 10 packages in 234ms
Installed 10 packages in 567ms
 + numpy==1.26.4                    ← green +, dim ==version
 + pandas==2.2.1
   ...
```

The authoritative spec is [`docs/phase-00-init/00-plan.md`](docs/phase-00-init/00-plan.md); every implementation here should match plan §5 (output sequence + colour scheme + 80 ms braille spinner).

## Implementations

| Language | Library | Run | Notes |
|---|---|---|---|
| [Python](python/) | [rich](https://github.com/Textualize/rich) | `uv run python -m fauxv` | Uses rich's built-in `dots` spinner; forces stdout to UTF-8 for Windows cp932 hosts. |
| [TypeScript](typescript/) | [listr2](https://github.com/listr2/listr2) + [chalk](https://github.com/chalk/chalk) | `npm install && npm start` | Runs via [tsx](https://github.com/privatenumber/tsx), no build step. npm is used in place of pnpm. |
| [Rust](rust/) | [indicatif](https://github.com/console-rs/indicatif) + [console](https://docs.rs/console) | `cargo run` | Braille frames passed explicitly to `ProgressStyle::tick_strings`. |
| [Go](go/) | [pterm](https://github.com/pterm/pterm) | `go run .` | `WithSequence(...)` overrides pterm's default half-block spinner; `WithShowTimer(false)` suppresses the appended "(0s)" suffix. |
| [Kotlin](kotlin/) | [mordant](https://github.com/ajalt/mordant) | `./gradlew run` | Manual spinner loop; mordant handles styling. Wrapper committed (pinned to Gradle 9.4.1); requires JDK 21. |

Each implementation directory has its own README with the full run recipe and library-specific caveats.

## Repo layout

```
fauxv/
├── README.md                      # this file
├── LICENSE                        # MIT
├── .gitignore
├── assets/
│   └── packages.txt               # shared 10-package dummy list
├── docs/
│   ├── README.md
│   ├── dev-log.md                 # cross-phase running log
│   └── phase-00-init/
│       ├── 00-plan.md             # authoritative spec (frozen during the phase)
│       ├── 00-dev-log.md          # in-phase trial-and-error notes
│       └── 00-decisions.md        # ADR-style design decisions
├── python/
├── typescript/
├── rust/
├── go/
└── kotlin/
```

Each language directory is self-contained: `cd` into it, follow its README, done. There is no root-level build system — the five implementations intentionally do not share code.

## Runtime-verification status (Phase 00)

Phase 00 was assembled on a Windows host with Smart App Control enabled, which blocks freshly-compiled unsigned exes. Verification was split across two environments:

- ✅ **Python**, **TypeScript**, **Kotlin** — executed on Windows; output matches plan §5.1.
- ✅ **Rust** — verified on **WSL2 Ubuntu** (same source tree, no code changes). See [ADR-004](docs/phase-00-init/00-decisions.md#adr-004-rust-and-go-verified-on-wsl2-ubuntu-not-native-windows) for why WSL rather than native Windows.
- 🟡 **Go** — WSL verification pending. pterm v0.12.83 requires Go 1.24; Ubuntu 24.04's apt-packaged Go is 1.22. `go.mod` now carries a `toolchain go1.24.0` directive so Go auto-downloads a matching toolchain on next build ([ADR-005](docs/phase-00-init/00-decisions.md#adr-005-pin-go-toolchain-to-124-via-toolchain-directive)).

If you're reproducing this locally on a clean machine, the fastest path is: Python + TypeScript + Kotlin on your host, Rust + Go inside WSL2 (or a Linux container). Kotlin is SAC-unaffected because JVM code runs inside the signed `java.exe` launcher.

## Target platforms

Tested against / intended for:

- macOS and Linux default terminals (truecolor, UTF-8).
- Windows Terminal with ANSI support.
- Legacy `cmd.exe` is **not** supported (no braille, no ANSI).

## Licence

[MIT](LICENSE).
