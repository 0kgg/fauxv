use console::style;
use indicatif::{ProgressBar, ProgressStyle};
use std::thread;
use std::time::{Duration, Instant};

const PACKAGES: &[(&str, &str)] = &[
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
];

const BRAILLE_FRAMES: &[&str] = &[
    "⠋", "⠙", "⠹", "⠸", "⠼", "⠴", "⠦", "⠧", "⠇", "⠏", "",
];

fn main() {
    let spinner = ProgressBar::new_spinner();
    spinner.set_style(
        ProgressStyle::with_template("{spinner:.cyan} {msg}")
            .expect("valid template")
            .tick_strings(BRAILLE_FRAMES),
    );
    spinner.set_message("Resolving dependencies...");
    spinner.enable_steady_tick(Duration::from_millis(80));

    let started = Instant::now();
    thread::sleep(Duration::from_millis(1200));
    let elapsed = started.elapsed().as_secs_f64();

    spinner.finish_and_clear();

    println!(
        "{} Resolved {} packages {}",
        style("✓").green().bold(),
        PACKAGES.len(),
        style(format!("in {elapsed:.2}s")).dim(),
    );
    println!(
        "Downloaded {} packages {}",
        PACKAGES.len(),
        style("in 234ms").dim(),
    );
    println!(
        "Installed {} packages {}",
        PACKAGES.len(),
        style("in 567ms").dim(),
    );

    for (name, version) in PACKAGES {
        println!(
            " {} {}{}",
            style("+").green(),
            name,
            style(format!("=={version}")).dim(),
        );
        thread::sleep(Duration::from_millis(70));
    }
}
