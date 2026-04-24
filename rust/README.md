# fauxv — Rust (indicatif)

Fake `uv sync` output using [indicatif](https://github.com/console-rs/indicatif) for the spinner and [console](https://docs.rs/console) (indicatif's styling companion) for the colored log lines.

## Run

```bash
cd rust
cargo run
```

For a release build with the spinner running against optimized code:

```bash
cargo run --release
```

## Implementation notes

- Braille frames are passed explicitly via `ProgressStyle::tick_strings` — exactly the 10 frames from plan §5.4 plus an empty "final" frame.
- Spinner color is set via the template token `{spinner:.cyan}`.
- `console::style(...).green().bold()` / `.dim()` handles the `✓`, `+`, and dim-suffix colors. `console` auto-enables ANSI on Windows 10+, so no extra setup is needed.
- Package list is hardcoded in [`src/main.rs`](src/main.rs) — 10 entries, identical to [`assets/packages.txt`](../assets/packages.txt). Plan §12-6 explicitly allows this.
- `enable_steady_tick(80ms)` drives the 12.5 fps redraw from plan §5.4.
