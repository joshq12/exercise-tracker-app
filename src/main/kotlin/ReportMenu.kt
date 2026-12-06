import service.ReportAPI
import utils.*
import java.time.LocalDate
import java.time.format.DateTimeParseException

val reportAPI = ReportAPI(api, workoutAPI, exerciseAPI)

// ---------------- Reports ----------------

fun reportMenu() {
    while (true) {
        printMenu(
            "Reports",
            listOf("Totals for a user", "Leaderboard (all users)", "Most popular exercises", "Personal bests for a user"),
            backLabel = "Back"
        )
        prompt("Choice: ")
        when (readlnOrNull()?.trim()) {
            "1" -> userTotalsReport()
            "2" -> leaderboardReport()
            "3" -> popularExercisesReport()
            "4" -> personalBestsReport()
            null, "0" -> return
            else -> failure("Invalid option.")
        }
    }
}

fun userTotalsReport() {
    val user = pickUser() ?: return
    val t = reportAPI.totalsFor(user)
    val bmi = reportAPI.bmi(user)
    heading("Totals for ${user.name}")
    println("  BMI             : $bmi (${reportAPI.bmiCategory(bmi)})")
    if (t.workouts == 0) {
        warning("${user.name} has not logged any workouts yet.")
        return
    }
    println("  Workouts logged : ${t.workouts}")
    println("  Total sets      : ${t.totalSets}")
    println("  Total reps      : ${t.totalReps}")
    println("  Total volume    : ${t.totalVolumeKg} kg")
    println("  Total time      : ${t.totalMinutes} min")
    println("  Calories burned : ${Math.round(t.totalCalories)}")
}

fun leaderboardReport() {
    val board = reportAPI.allUserTotals()
    if (board.isEmpty()) {
        warning("No users saved yet.")
        return
    }
    heading("Leaderboard (calories burned)")
    board.forEachIndexed { i, t ->
        println("  ${i + 1}. ${t.user.name.padEnd(15)} ${Math.round(t.totalCalories).toString().padStart(6)} kcal  ${t.workouts} workout(s)")
    }
}

fun popularExercisesReport() {
    val popular = reportAPI.mostPopularExercises()
    if (popular.isEmpty()) {
        warning("No workouts logged.")
        return
    }
    heading("Most popular exercises")
    popular.forEach { println("  ${it.exercise.name.padEnd(16)} logged ${it.timesLogged} time(s)") }
}

fun personalBestsReport() {
    val user = pickUser() ?: return
    val bests = reportAPI.personalBests(user)
    if (bests.isEmpty()) {
        warning("${user.name} has not logged any workouts yet.")
        return
    }
    heading("Personal bests for ${user.name}")
    bests.forEach { println("  ${it.exercise.name.padEnd(16)} ${it.bestWeightKg} kg") }
}

// ---------------- Search ----------------

fun searchMenu() {
    while (true) {
        printMenu(
            "Search",
            listOf(
                "Users by name or email",
                "Exercises by name, muscle group, equipment or difficulty",
                "Workouts for an exercise",
                "Workouts between two dates"
            ),
            backLabel = "Back"
        )
        prompt("Choice: ")
        when (readlnOrNull()?.trim()) {
            "1" -> searchUsers()
            "2" -> searchExercises()
            "3" -> searchWorkoutsByExercise()
            "4" -> searchWorkoutsByDate()
            null, "0" -> return
            else -> failure("Invalid option.")
        }
    }
}

fun searchUsers() {
    val results = api.search(readText("Search for: "))
    if (results.isEmpty()) {
        warning("No users matched.")
        return
    }
    success("${results.size} user(s) found:")
    results.forEach { println("  $it") }
}

fun searchExercises() {
    val results = exerciseAPI.search(readText("Search for: "))
    if (results.isEmpty()) {
        warning("No exercises matched.")
        return
    }
    success("${results.size} exercise(s) found:")
    results.forEach {
        println("  ${it.id}) ${it.name} - ${it.muscleGroup}, ${it.equipment}, ${it.difficultyLevel}, ${it.caloriesPerMin} kcal/min")
    }
}

fun searchWorkoutsByExercise() {
    val exercise = pickExercise()
    heading("Workouts for ${exercise.name}")
    listWorkouts(workoutAPI.forExercise(exercise.id))
}

/** Reads a date like 2026-12-06. Pressing Enter uses [default]. */
fun readDate(label: String, default: LocalDate): LocalDate {
    while (true) {
        prompt("$label (YYYY-MM-DD, Enter = $default): ")
        val text = readlnOrNull()?.trim().orEmpty()
        if (text.isEmpty()) return default
        try {
            return LocalDate.parse(text)
        } catch (e: DateTimeParseException) {
            failure("That is not a valid date. Example: 2026-12-06")
        }
    }
}

fun searchWorkoutsByDate() {
    val today = LocalDate.now()
    val from = readDate("From date", today.minusDays(7))
    val to = readDate("To date", today)
    if (from.isAfter(to)) {
        failure("The 'from' date must be on or before the 'to' date.")
        return
    }
    heading("Workouts from $from to $to")
    listWorkouts(workoutAPI.between(from, to))

    val useColor = true

    fun success(text: String) = println(AnsiColor.GREEN.paint(text, useColor))

    fun failure(text: String) = println(AnsiColor.RED.paint(text, useColor))

    fun warning(text: String) = println(AnsiColor.YELLOW.paint(text, useColor))

    fun prompt(text: String) = print(AnsiColor.BLUE.paint(text, useColor))
}