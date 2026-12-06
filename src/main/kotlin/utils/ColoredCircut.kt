package utils

enum class AnsiColor(val code: String) {
    RESET("\u001B[0m"),
    BOLD("\u001B[1m"),
    RED("\u001B[31m"),
    GREEN("\u001B[32m"),
    YELLOW("\u001B[33m"),
    BLUE("\u001B[34m"),
    MAGENTA("\u001B[35m"),
    CYAN("\u001B[36m"),
    BG_RED("\u001B[41m"),
    BG_GREEN("\u001B[42m");

    fun paint(text: String, enabled: Boolean = true): String =
        if (enabled) "$code$text${RESET.code}" else text
}

/** Set to false if your terminal shows codes like [32m instead of colours. **/
var useColor = true

/** Prints a coloured menu: a bold cyan title, yellow numbers, red "0" option. */
fun printMenu(title: String, options: List<String>, backLabel: String = "Quit") {
    println()
    println(AnsiColor.CYAN.paint(AnsiColor.BOLD.paint("=== $title ===", useColor), useColor))
    options.forEachIndexed { i, text ->
        println("  ${AnsiColor.YELLOW.paint("${i + 1})", useColor)} $text")
    }
    println("  ${AnsiColor.RED.paint("0)", useColor)} $backLabel")
}

fun heading(text: String) =
    println("\n" + AnsiColor.MAGENTA.paint(AnsiColor.BOLD.paint("--- $text ---", useColor), useColor))

fun success(text: String) = println(AnsiColor.GREEN.paint("✔ $text", useColor))

fun error(text: String) = println(AnsiColor.RED.paint("✘ $text", useColor))

fun warning(text: String) = println(AnsiColor.YELLOW.paint(text, useColor))

/** Prompt text in blue; use instead of print("...: "). */
fun prompt(text: String) = print(AnsiColor.BLUE.paint(text, useColor))

fun failure(text: String) = println(AnsiColor.RED.paint(text, useColor))