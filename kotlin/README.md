# fauxv — Kotlin (mordant)

Fake `uv sync` output using [mordant](https://github.com/ajalt/mordant) for styling and a hand-rolled braille spinner loop (mordant's widget-based `Spinner.Dots` would also work, but the manual loop stays closer to the other five implementations in this repo).

## Run

**First-time setup** (this repo does not commit a Gradle wrapper):

```bash
cd kotlin
gradle wrapper
./gradlew run
```

After the wrapper is generated, subsequent runs only need:

```bash
./gradlew run
```

Requires a JDK 17+ installed (or toggle the `jvmToolchain(...)` in `build.gradle.kts` to match). Gradle 8.5+ is recommended.

## Runtime-verification status

**This demo has not yet been executed in a JVM.** Plan §T5 lists Kotlin, but the Claude Code host used for Phase 00 had no JDK / Gradle / Kotlin toolchain. Rationale for deferring runtime verification — and the pointer to the first follow-up action — is in [`../docs/phase-00-init/00-decisions.md` (ADR-001)](../docs/phase-00-init/00-decisions.md).

If the demo misbehaves on first run, the most likely places to look are:

- mordant import paths — the `com.github.ajalt.mordant.rendering.TextColors.*` and `TextStyles.*` names match the 2.x branch; 3.x renamed some packages.
- `\r` / `System.out.flush()` behaviour under Gradle's `run` task — Gradle may line-buffer the JVM's stdout unless you pass `--console=plain` or attach a TTY. In that case, the spinner redraw won't animate, but the final output is unchanged.

## Implementation notes

- Braille frames are driven by an inline `while (System.currentTimeMillis() < deadline)` loop with a 80 ms sleep — matches plan §5.4.
- Mordant styles are composed with `+` (e.g. `bold + green`) and applied as function calls: `(bold + green)("✓")`.
- `dim(...)` renders the standard ANSI "faint" SGR attribute; on terminals that don't honour it (some Windows consoles), the text still reads fine since the spec asks for "dim / gray" — either rendering satisfies §5.3.
