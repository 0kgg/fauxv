"""Fake `uv sync` output: spinner -> resolved line -> package list."""

from __future__ import annotations

import sys
import time

from rich.console import Console

if hasattr(sys.stdout, "reconfigure"):
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")

PACKAGES: list[tuple[str, str]] = [
    ("numpy", "1.26.4"),
    ("pandas", "2.2.1"),
    ("requests", "2.31.0"),
    ("click", "8.1.7"),
    ("rich", "13.7.1"),
    ("pydantic", "2.6.4"),
    ("httpx", "0.27.0"),
    ("fastapi", "0.110.0"),
    ("uvicorn", "0.29.0"),
    ("orjson", "3.9.15"),
]


def main() -> None:
    console = Console()

    resolve_start = time.monotonic()
    with console.status(
        "Resolving dependencies...",
        spinner="dots",
        spinner_style="cyan",
    ):
        time.sleep(1.2)
    resolve_elapsed = time.monotonic() - resolve_start

    console.print(
        f"[bold green]✓[/bold green] Resolved {len(PACKAGES)} packages "
        f"[dim]in {resolve_elapsed:.2f}s[/dim]"
    )
    console.print(f"Downloaded {len(PACKAGES)} packages [dim]in 234ms[/dim]")
    console.print(f"Installed {len(PACKAGES)} packages [dim]in 567ms[/dim]")

    for name, version in PACKAGES:
        console.print(f" [green]+[/green] {name}[dim]=={version}[/dim]")
        time.sleep(0.07)


if __name__ == "__main__":
    main()
