import models.User
import service.UserAPI
import utils.workoutAPI
import utils.workoutMenu
import utils.AnsiColor
val api = UserAPI()

fun main() {
    while (true) {
        println()
        println(AnsiColor.CYAN.paint(AnsiColor.BOLD.paint("=== Exercise Tracker ===")))
        println(AnsiColor.YELLOW.paint("1)") + " Add a user")
        println(AnsiColor.YELLOW.paint("2)") + " List users")
        println(AnsiColor.YELLOW.paint("3)") + " Delete a user")
        println(AnsiColor.YELLOW.paint("4)") + " Workouts")
        println(AnsiColor.RED.paint("0)") + " Quit")
        print(AnsiColor.GREEN.paint("Choice: "))
        println(AnsiColor.YELLOW.paint("5)") + " Reports")
        println(AnsiColor.BOLD.paint("6)") + " Search")
        when (readlnOrNull()?.trim()) {
            "1" -> addUser()
            "2" -> listUsers()
            "3" -> deleteUser()
            "4" -> workoutMenu()
            "5" -> reportMenu()
            "6" -> searchMenu()
            null, "0" -> {
                println(AnsiColor.GREEN.paint("Goodbye!"))
                return
            }
            else -> println(AnsiColor.RED.paint("Invalid option."))
        }
    }
}
fun readName(): String {
    while (true) {
        print("Name: ")
        val name = readlnOrNull()?.trim().orEmpty().replace("|", " ")
        if (name.isNotEmpty()) return name
        println("Name cannot be empty.")
    }
}

fun readEmail(): String {
    while (true) {
        print("Email: ")
        val email = readlnOrNull()?.trim().orEmpty()
        if (!Regex("^[^@\\s|]+@[^@\\s|]+\\.[^@\\s|]+$").matches(email)) {
            println("That doesn't look like a valid email (example: name@example.com).")
        } else if (api.emailExists(email)) {
            println("That email is already used by another user.")
        } else {
            return email
        }
    }
}

fun readGender(): String {
    while (true) {
        print("Gender (1 = Male, 2 = Female): ")
        when (readlnOrNull()?.trim()) {
            "1" -> return "Male"
            "2" -> return "Female"
            else -> println("Please type 1 or 2.")
        }
    }
}

fun readNumber(prompt: String, min: Double, max: Double): Double {
    while (true) {
        print(prompt)
        val value = readlnOrNull()?.trim()?.replace(',', '.')?.toDoubleOrNull()
        if (value != null && value in min..max) return value
        println("Please enter a number between $min and $max.")
    }
}

fun readHeightCm(): Double {
    while (true) {
        print("Height unit (1 = cm, 2 = feet and inches): ")
        when (readlnOrNull()?.trim()) {
            "1" -> return readNumber("Height in cm: ", 50.0, 272.0)
            "2" -> {
                val feet = readNumber("Feet: ", 1.0, 8.0)
                val inches = readNumber("Inches: ", 0.0, 11.9)
                val cm = Math.round((feet * 12 + inches) * 2.54 * 10) / 10.0
                if (cm in 50.0..272.0) return cm
                println("That height is outside the allowed range (50 to 272 cm).")
            }
            else -> println("Please type 1 or 2.")
        }
    }
}

fun addUser() {
    println("\n--- Add a user ---")
    val user: User = api.createUser(
        name = readName(),
        email = readEmail(),
        gender = readGender(),
        heightCm = readHeightCm(),
        currentWeightKg = readNumber("Current weight in kg: ", 20.0, 500.0)
    )

    println("\nYou entered:\n  $user")
    while (true) {
        print("Save this user (S) or discard it (D)? ")
        when (readlnOrNull()?.trim()?.lowercase()) {
            "s" -> {
                api.add(user)
                println("Saved with ID ${user.id}.")
                return
            }
            "d" -> {
                println("Discarded. Nothing was saved.")
                return
            }
            else -> println("Please type S or D.")
        }
    }
}

fun listUsers() {
    val users = api.all()
    if (users.isEmpty()) {
        println("No users saved yet.")
        return
    }
    users.forEach { println("  $it") }
}

fun deleteUser() {
    if (api.all().isEmpty()) {
        println("No users saved yet.")
        return
    }
    listUsers()
    print("ID of the user to delete: ")
    val id = readlnOrNull()?.trim()?.toIntOrNull()
    val user = id?.let { api.findById(it) }
    if (user == null) {
        println("No user with that ID.")
        return
    }
    print("Delete ${user.name}? (y/n): ")
    if (readlnOrNull()?.trim()?.lowercase() == "y") {
        api.delete(user.id)
        val removed = workoutAPI.deleteForUser(user.id)
        println("Deleted (and $removed workout(s) belonging to them).")
    } else {
        println("Cancelled.")
    }
    fun AnsiColor() {
        println(utils.AnsiColor.GREEN.paint("colour test"))
    }
}