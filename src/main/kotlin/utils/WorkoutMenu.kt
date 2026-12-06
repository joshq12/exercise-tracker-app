package utils

import api
import listUsers
import models.User
import models.UserWeightWorkout
import models.WeightExercise
import readNumber
import service.WeightExerciseAPI
import service.WorkoutAPI

val workoutAPI = WorkoutAPI()
val exerciseAPI = WeightExerciseAPI()

fun workoutMenu() {
    while (true) {
        println()
        println(AnsiColor.CYAN.paint(AnsiColor.BOLD.paint("=== Workouts ===")))
        println(AnsiColor.YELLOW.paint("1)") + " Log a workout")
        println(AnsiColor.YELLOW.paint("2)") + " List all workouts")
        println(AnsiColor.YELLOW.paint("3)") + " List workouts for a user")
        println(AnsiColor.YELLOW.paint("4)") + " Update a workout")
        println(AnsiColor.YELLOW.paint("5)") + " Delete a workout")
        println(AnsiColor.YELLOW.paint("6)") + " List exercises")
        println(AnsiColor.YELLOW.paint("7)") + " Add an exercise")
        println(AnsiColor.RED.paint("0)") + " Back")
        print(AnsiColor.GREEN.paint("Choice: "))

        when (readlnOrNull()?.trim()) {
            "1" -> logWorkout()
            "2" -> listWorkouts(workoutAPI.all())
            "3" -> listWorkoutsForUser()
            "4" -> updateWorkout()
            "5" -> deleteWorkout()
            "6" -> listExercises()
            "7" -> addExercise()
            null, "0" -> return
            else -> println(AnsiColor.RED.paint("Invalid option."))
        }
    }
}


fun readInt(prompt: String, min: Int, max: Int): Int {
    while (true) {
        print(prompt)
        val value = readlnOrNull()?.trim()?.toIntOrNull()
        if (value != null && value in min..max) return value
        println("Please enter a whole number between $min and $max.")
    }
}

fun readText(prompt: String): String {
    while (true) {
        print(prompt)
        val text = readlnOrNull()?.trim().orEmpty()
        if (text.isNotEmpty()) return text
        println("This cannot be empty.")
    }
}

/** Asks for a user ID until a real one is entered. Returns null if there are no users. */
fun pickUser(): User? {
    if (api.all().isEmpty()) {
        println("No users saved yet. Add a user first.")
        return null
    }
    listUsers()
    while (true) {
        print("User ID: ")
        val user = readlnOrNull()?.trim()?.toIntOrNull()?.let { api.findById(it) }
        if (user != null) return user
        println("No user with that ID.")
    }
}

fun pickExercise(): WeightExercise {
    listExercises()
    while (true) {
        print("Exercise ID: ")
        val exercise = readlnOrNull()?.trim()?.toIntOrNull()?.let { exerciseAPI.findById(it) }
        if (exercise != null) return exercise
        println("No exercise with that ID.")
    }
}

/** Shows a workout with the user's and exercise's names instead of just IDs. */
fun describe(w: UserWeightWorkout): String {
    val userName = api.findById(w.userId)?.name ?: "unknown user"
    val exerciseName = exerciseAPI.findById(w.exerciseId)?.name ?: "unknown exercise"
    return "#${w.workoutId} ${w.workoutDate}  $userName - $exerciseName: " +
            "${w.sets} x ${w.reps} @ ${w.weightKg} kg, ${w.durationMinutes} min, rest ${w.restSeconds}s"
}

fun listWorkouts(workouts: List<UserWeightWorkout>) {
    if (workouts.isEmpty()) {
        println("No workouts logged.")
        return
    }
    workouts.forEach { println("  ${describe(it)}") }
}

fun listExercises() {
    exerciseAPI.all().forEach {
        println("  ${it.id}) ${it.name} - ${it.muscleGroup}, ${it.equipment}, ${it.difficultyLevel}, ${it.caloriesPerMin} kcal/min")
    }
}

fun logWorkout() {
    println("\n--- Log a workout ---")
    val user = pickUser() ?: return
    val exercise = pickExercise()
    val workout = workoutAPI.log(
        userId = user.id,
        exerciseId = exercise.id,
        sets = readInt("Sets: ", 1, 100),
        reps = readInt("Reps per set: ", 1, 1000),
        weightKg = readNumber("Weight in kg (0 for bodyweight): ", 0.0, 1000.0),
        durationMinutes = readInt("Duration in minutes: ", 1, 600),
        restSeconds = readInt("Rest between sets in seconds: ", 0, 3600)
    )
    val calories = exercise.caloriesPerMin * workout.durationMinutes
    println("Logged: ${describe(workout)}")
    println("Estimated calories burned: ${"%.0f".format(calories)}")
}

fun listWorkoutsForUser() {
    val user = pickUser() ?: return
    println("\nWorkouts for ${user.name}:")
    listWorkouts(workoutAPI.forUser(user.id))
}

/** Asks for a workout ID. Returns null if none exist or the ID is wrong. */
fun pickWorkout(): UserWeightWorkout? {
    if (workoutAPI.all().isEmpty()) {
        println("No workouts logged.")
        return null
    }
    listWorkouts(workoutAPI.all())
    print("Workout ID: ")
    val workout = readlnOrNull()?.trim()?.toIntOrNull()?.let { workoutAPI.findById(it) }
    if (workout == null) println("No workout with that ID.")
    return workout
}

fun updateWorkout() {
    val workout = pickWorkout() ?: return
    println("Enter the new values:")
    workout.sets = readInt("Sets (was ${workout.sets}): ", 1, 100)
    workout.reps = readInt("Reps per set (was ${workout.reps}): ", 1, 1000)
    workout.weightKg = readNumber("Weight in kg (was ${workout.weightKg}): ", 0.0, 1000.0)
    workout.durationMinutes = readInt("Duration in minutes (was ${workout.durationMinutes}): ", 1, 600)
    workout.restSeconds = readInt("Rest in seconds (was ${workout.restSeconds}): ", 0, 3600)
    println("Updated: ${describe(workout)}")
}

fun deleteWorkout() {
    val workout = pickWorkout() ?: return
    print("Delete workout #${workout.workoutId}? (y/n): ")
    if (readlnOrNull()?.trim()?.lowercase() == "y") {
        workoutAPI.delete(workout.workoutId)
        println("Deleted.")
    } else {
        println("Cancelled.")
    }
}

fun addExercise() {
    println("\n--- Add an exercise ---")
    val exercise = exerciseAPI.add(
        name = readText("Name: "),
        muscleGroup = readText("Muscle group: "),
        equipment = readText("Equipment: "),
        difficultyLevel = readText("Difficulty (Beginner/Intermediate/Advanced): "),
        caloriesPerMin = readNumber("Calories per minute: ", 0.0, 50.0)
    )
    println("Added with ID ${exercise.id}.")
}
