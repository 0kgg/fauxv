# fauxv — Kotlin (mordant)

Fake `uv sync` output using [mordant](https://github.com/ajalt/mordant) for styling and a hand-rolled braille spinner loop (mordant's widget-based `Spinner.Dots` would also work, but the manual loop stays closer to the other five implementations in this repo).

## Run

```bash
cd kotlin
./gradlew run
```

The Gradle wrapper (`gradlew`, `gradlew.bat`, `gradle/wrapper/*`) is committed and pins Gradle 9.4.1. Requires a JDK 21 — see the toolchain note below if you want to use a different JDK.

## Implementation notes

- **JDK 21 toolchain.** `build.gradle.kts` declares `kotlin { jvmToolchain(21) }`, matching the Temurin 21 used during verification. To target a different LTS, edit that one line.
- **UTF-8 stdout.** `main()` wraps `System.out` / `System.err` in UTF-8 `PrintStream`s before any output. On Japanese Windows the default console code page is cp932, which can't encode the braille frames or `✓` and renders them as `?`. Forcing UTF-8 at the process level fixes it for both the spinner (written directly via `print`) and mordant's own output.
- **Braille spinner.** A plain `while` loop ticks the 10 frames from plan §5.4 at 80 ms intervals, calling `System.out.flush()` each tick so Gradle's stdout buffering doesn't swallow the redraw.
- **Mordant styling.** Styles compose with `+` (e.g. `bold + green`) and apply as function calls: `(bold + green)("✓")`. `dim(...)` renders ANSI faint.
- **Package list** is hardcoded in `src/main/kotlin/Main.kt`; plan §12-6 permits that.

## Gradle deprecation warning

`gradle wrapper` prints "Deprecated Gradle features were used in this build, making it incompatible with Gradle 10." This is benign: it comes from the Kotlin 2.0.21 plugin, not our build script. A Kotlin plugin bump will clear it once the ecosystem catches up to Gradle 10.

## Implementation notes

- Braille frames are driven by an inline `while (System.currentTimeMillis() < deadline)` loop with a 80 ms sleep — matches plan §5.4.
- Mordant styles are composed with `+` (e.g. `bold + green`) and applied as function calls: `(bold + green)("✓")`.
- `dim(...)` renders the standard ANSI "faint" SGR attribute; on terminals that don't honour it (some Windows consoles), the text still reads fine since the spec asks for "dim / gray" — either rendering satisfies §5.3.
