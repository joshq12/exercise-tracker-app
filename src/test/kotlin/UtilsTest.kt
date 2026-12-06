package utils

import java.io.ByteArrayOutputStream
import java.io.PrintStream
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ValidatorsTest {
    @Test
    fun `accepts normal emails`() {
        assertTrue(Validators.isValidEmail("name@example.com"))
        assertTrue(Validators.isValidEmail("  a.b@c.ie  "))
    }

    @Test
    fun `rejects bad emails`() {
        assertFalse(Validators.isValidEmail(""))
        assertFalse(Validators.isValidEmail("name"))
        assertFalse(Validators.isValidEmail("name@example"))
        assertFalse(Validators.isValidEmail("na me@example.com"))
        assertFalse(Validators.isValidEmail("a@b@c.com"))
    }
}

class ColorsTest {
    private val originalOut = System.out

    /** Runs [block] and returns everything it printed. */
    private fun captureOutput(block: () -> Unit): String {
        val buffer = ByteArrayOutputStream()
        System.setOut(PrintStream(buffer, true))
        block()
        System.setOut(originalOut)
        return buffer.toString().replace("\r\n", "\n")
    }

    @AfterTest
    fun reset() {
        System.setOut(originalOut)
        useColor = true
    }

    @Test
    fun `paint wraps text in the colour code and reset`() {
        assertEquals("\u001B[32mhi\u001B[0m", AnsiColor.GREEN.paint("hi"))
    }

    @Test
    fun `paint returns plain text when disabled`() {
        assertEquals("hi", AnsiColor.GREEN.paint("hi", enabled = false))
    }

    @Test
    fun `prompt prints blue text without a new line`() {
        assertEquals("\u001B[34mName: \u001B[0m", captureOutput { prompt("Name: ") })
    }

    @Test
    fun `printMenu numbers the options and adds the 0 option`() {
        useColor = false
        val out = captureOutput { printMenu("Test", listOf("First", "Second"), backLabel = "Back") }
        assertEquals("\n=== Test ===\n  1) First\n  2) Second\n  0) Back\n", out)
    }

    @Test
    fun `heading prints the title between dashes`() {
        useColor = false
        assertEquals("\n--- Title ---\n", captureOutput { heading("Title") })
    }
}