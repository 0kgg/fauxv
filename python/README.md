# fauxv — Python (rich)

Fake `uv sync` output using [rich](https://github.com/Textualize/rich)'s `Console.status` (braille "dots" spinner) plus styled `console.print` lines.

## Run

```bash
cd python
uv run python -m fauxv
```

The first invocation resolves dependencies and creates `.venv/` — subsequent runs start instantly.

`uv run fauxv` also works when the generated `fauxv.exe` console script isn't blocked by OS policy; on Windows under Smart App Control / WDAC that exe can be blocked (`os error 4551`), so the `python -m fauxv` form is recommended as the default.

## Implementation notes

- Spinner: `rich`'s built-in `dots` preset already uses the braille frames `⠋ ⠙ ⠹ ⠸ ⠼ ⠴ ⠦ ⠧ ⠇ ⠏`.
- Colors: `bold green` for `✓`, `green` for `+`, `dim` for version suffixes and elapsed time — matches plan §5.3.
- Package list is hardcoded in [`src/fauxv/main.py`](src/fauxv/main.py) (plan §12-6 allows this as long as the 10 entries are identical to [`assets/packages.txt`](../assets/packages.txt)).
- Entry point is wired via `[project.scripts]` in [`pyproject.toml`](pyproject.toml) so `uv run fauxv` works from a fresh clone.
