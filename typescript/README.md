# fauxv — TypeScript (listr2 + chalk)

Fake `uv sync` output using [listr2](https://github.com/listr2/listr2) for the braille spinner / completion-checkmark line, plus [chalk](https://github.com/chalk/chalk) for the rest.

## Run

```bash
cd typescript
npm install
npm start
```

Uses [tsx](https://github.com/privatenumber/tsx) as the runtime — no build step.

## Implementation notes

- `listr2` defaults to the `cli-spinners` "dots" preset, which matches the braille frames in plan §5.4.
- The resolved-line is produced by mutating `task.title` inside the task body; listr2 then renders it as `✔ <updated title>` on completion. The symbol is `✔` (listr2's default) rather than the exact `✓` from the spec — both are green check glyphs, and plan §5.1 allows "完全一致でなくてもよい".
- Download / Install / `+ package` lines are printed straight to stdout with chalk after listr2 finishes.
- ESM only (`"type": "module"` in `package.json`) because both listr2 and chalk v5 are ESM.
- `packageManager` field is intentionally omitted; plan §12-3 allows npm, and not pinning a manager avoids Corepack friction on contributor machines.
