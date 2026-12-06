package service

import utils.AnsiColor
import models.UserWeightWorkout
import java.time.LocalDate

class WorkoutAPI {
    private val workouts = mutableListOf<UserWeightWorkout>()
    private var nextId = 1

    fun log(
        userId: Int,
        exerciseId: Int,
        sets: Int,
        reps: Int,
        weightKg: Double,
        durationMinutes: Int,
        restSeconds: Int
    ): UserWeightWorkout {
        val workout = UserWeightWorkout(
            workoutId = nextId++,
            userId = userId,
            exerciseId = exerciseId,
            workoutDate = LocalDate.now(),
            sets = sets,
            reps = reps,
            weightKg = weightKg,
            durationMinutes = durationMinutes,
            restSeconds = restSeconds
        )
        workouts.add(workout)
        return workout
    }

    fun all(): List<UserWeightWorkout> = workouts.toList()

    fun findById(workoutId: Int): UserWeightWorkout? = workouts.find { it.workoutId == workoutId }

    fun forUser(userId: Int): List<UserWeightWorkout> = workouts.filter { it.userId == userId }

    fun delete(workoutId: Int): Boolean = workouts.removeIf { it.workoutId == workoutId }

    fun deleteForUser(userId: Int): Int {
        val before = workouts.size
        workouts.removeIf { it.userId == userId }
        return before - workouts.size
    }

    fun forExercise(exerciseId: Int): List<UserWeightWorkout> = workouts.filter { it.exerciseId == exerciseId }

    /** Workouts from [from] to [to], both days included. */
    fun between(from: LocalDate, to: LocalDate): List<UserWeightWorkout> =
        workouts.filter { !it.workoutDate.isBefore(from) && !it.workoutDate.isAfter(to) }
}

