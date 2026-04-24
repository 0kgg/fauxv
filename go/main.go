package main

import (
	"fmt"
	"time"

	"github.com/pterm/pterm"
)

var packages = [...]struct {
	name, version string
}{
	{"numpy", "1.26.4"},
	{"pandas", "2.2.1"},
	{"requests", "2.31.0"},
	{"click", "8.1.7"},
	{"rich", "13.7.1"},
	{"pydantic", "2.6.4"},
	{"httpx", "0.27.0"},
	{"fastapi", "0.110.0"},
	{"uvicorn", "0.29.0"},
	{"orjson", "3.9.15"},
}

var brailleFrames = []string{
	"⠋", "⠙", "⠹", "⠸", "⠼", "⠴", "⠦", "⠧", "⠇", "⠏",
}

func main() {
	spinner, _ := pterm.DefaultSpinner.
		WithSequence(brailleFrames...).
		WithDelay(80 * time.Millisecond).
		WithStyle(pterm.NewStyle(pterm.FgCyan)).
		WithShowTimer(false).
		WithRemoveWhenDone(true).
		WithText("Resolving dependencies...").
		Start()

	start := time.Now()
	time.Sleep(1200 * time.Millisecond)
	elapsed := time.Since(start).Seconds()

	if err := spinner.Stop(); err != nil {
		fmt.Fprintln(pterm.Error.Writer, err)
	}

	green := pterm.NewStyle(pterm.FgGreen)
	greenBold := pterm.NewStyle(pterm.FgGreen, pterm.Bold)
	dim := pterm.NewStyle(pterm.FgGray)

	fmt.Printf("%s Resolved %d packages %s\n",
		greenBold.Sprint("✓"),
		len(packages),
		dim.Sprintf("in %.2fs", elapsed),
	)
	fmt.Printf("Downloaded %d packages %s\n", len(packages), dim.Sprint("in 234ms"))
	fmt.Printf("Installed %d packages %s\n", len(packages), dim.Sprint("in 567ms"))

	for _, p := range packages {
		fmt.Printf(" %s %s%s\n",
			green.Sprint("+"),
			p.name,
			dim.Sprintf("==%s", p.version),
		)
		time.Sleep(70 * time.Millisecond)
	}
}
