# fauxv — Go (pterm)

Fake `uv sync` output using [pterm](https://github.com/pterm/pterm) for the spinner and styled output.

## Run

```bash
cd go
go run .
```

`go run .` fetches `github.com/pterm/pterm` into the module cache on the first invocation and then executes.

## Implementation notes

- The braille frames are passed to pterm explicitly via `WithSequence(...)` — pterm's default `DefaultSpinner` uses half-block frames, which don't match plan §5.4.
- `WithDelay(80ms)` sets the 12.5 fps cadence.
- `WithRemoveWhenDone(true)` clears the spinner line once resolve completes, so the subsequent `✓ Resolved ...` line lands cleanly.
- Colors are composed via `pterm.NewStyle(pterm.FgGreen, pterm.Bold)` etc. Gray is used for the dim suffix — pterm has no dedicated "dim" attribute, but `FgGray` renders as the standard dimmed grey on Windows Terminal / modern terminals.
- Package list is hardcoded — plan §12-6 allows this.
