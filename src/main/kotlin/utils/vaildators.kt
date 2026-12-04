package utils

object Validators {
    private val emailRegex = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun isValidEmail(text: String): Boolean = emailRegex.matches(text.trim())
}