import com.github.ajalt.mordant.rendering.TextColors.cyan
import com.github.ajalt.mordant.rendering.TextColors.green
import com.github.ajalt.mordant.rendering.TextStyles.bold
import com.github.ajalt.mordant.rendering.TextStyles.dim
import com.github.ajalt.mordant.terminal.Terminal
import java.io.PrintStream
import java.nio.charset.StandardCharsets

private val PACKAGES = listOf(
    "numpy" to "1.26.4",
    "pandas" to "2.2.1",
    "requests" to "2.31.0",
    "click" to "8.1.7",
    "rich" to "13.7.1",
    "pydantic" to "2.6.4",
    "httpx" to "0.27.0",
    "fastapi" to "0.110.0",
    "uvicorn" to "0.29.0",
    "orjson" to "3.9.15",
)

private val BRAILLE_FRAMES = listOf(
    "⠋", "⠙", "⠹", "⠸", "⠼", "⠴", "⠦", "⠧", "⠇", "⠏",
)

fun main() {
    System.setOut(PrintStream(System.out, true, StandardCharsets.UTF_8))
    System.setErr(PrintStream(System.err, true, StandardCharsets.UTF_8))

    val terminal = Terminal()

    val start = System.currentTimeMillis()
    val spinnerUntil = start + 1200
    var frame = 0
    while (System.currentTimeMillis() < spinnerUntil) {
        val glyph = cyan(BRAILLE_FRAMES[frame % BRAILLE_FRAMES.size])
        print("\r$glyph Resolving dependencies...")
        System.out.flush()
        Thread.sleep(80)
        frame++
    }
    print("\r" + " ".repeat(40) + "\r")
    System.out.flush()

    val elapsed = (System.currentTimeMillis() - start) / 1000.0

    terminal.println(
        "${(bold + green)("✓")} Resolved ${PACKAGES.size} packages ${dim("in %.2fs".format(elapsed))}",
    )
    terminal.println("Downloaded ${PACKAGES.size} packages ${dim("in 234ms")}")
    terminal.println("Installed ${PACKAGES.size} packages ${dim("in 567ms")}")

    for ((name, version) in PACKAGES) {
        terminal.println(" ${green("+")} $name${dim("==$version")}")
        Thread.sleep(70)
    }
}
