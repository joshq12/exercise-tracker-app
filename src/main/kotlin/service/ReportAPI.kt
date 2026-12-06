package service

import models.User
import models.UserWeightWorkout
import models.WeightExercise

/** Totals for one user, worked out from their logged workouts. */
data class UserTotals(
    val user: User,
    val workouts: Int,
    val totalSets: Int,
    val totalReps: Int,
    val totalVolumeKg: Double,   // sets x reps x weight, added up
    val totalMinutes: Int,
    val totalCalories: Double
)

/** How many times an exercise has been logged, across all users. */
data class ExerciseCount(val exercise: WeightExercise, val timesLogged: Int)

/** The heaviest weight a user has logged for one exercise. */
data class PersonalBest(val exercise: WeightExercise, val bestWeightKg: Double)

/**
 * Reports built from users, workouts and exercises.
 * It only reads data; it never changes anything.
 */
class ReportAPI(
    private val users: UserAPI,
    private val workouts: WorkoutAPI,
    private val exercises: WeightExerciseAPI
) {
    /** Calories for one workout: the exercise's calories per minute x duration. 0 if the exercise is gone. */
    fun caloriesFor(workout: UserWeightWorkout): Double =
        (exercises.findById(workout.exerciseId)?.caloriesPerMin ?: 0.0) * workout.durationMinutes

    fun totalsFor(user: User): UserTotals {
        val list = workouts.forUser(user.id)
        return UserTotals(
            user = user,
            workouts = list.size,
            totalSets = list.sumOf { it.sets },
            totalReps = list.sumOf { it.sets * it.reps },
            totalVolumeKg = list.sumOf { it.sets * it.reps * it.weightKg },
            totalMinutes = list.sumOf { it.durationMinutes },
            totalCalories = list.sumOf { caloriesFor(it) }
        )
    }

    /** Totals for every user, most calories burned first (a leaderboard). */
    fun allUserTotals(): List<UserTotals> =
        users.all().map { totalsFor(it) }.sortedByDescending { it.totalCalories }

    /** Exercises that have been logged, most popular first. Unused exercises are left out. */
    fun mostPopularExercises(): List<ExerciseCount> =
        workouts.all()
            .groupingBy { it.exerciseId }
            .eachCount()
            .mapNotNull { (id, count) -> exercises.findById(id)?.let { ExerciseCount(it, count) } }
            .sortedByDescending { it.timesLogged }

    /** The heaviest weight [user] has logged for each exercise, sorted by exercise name. */
    fun personalBests(user: User): List<PersonalBest> =
        workouts.forUser(user.id)
            .groupBy { it.exerciseId }
            .mapNotNull { (id, list) ->
                exercises.findById(id)?.let { PersonalBest(it, list.maxOf { w -> w.weightKg }) }
            }
            .sortedBy { it.exercise.name }

    /** BMI = weight (kg) / height (m) squared, rounded to 1 decimal place. */
    fun bmi(user: User): Double {
        val metres = user.heightCm / 100
        return Math.round(user.currentWeightKg / (metres * metres) * 10) / 10.0
    }

    fun bmiCategory(bmi: Double): String = when {
        bmi < 18.5 -> "Underweight"
        bmi < 25.0 -> "Healthy"
        bmi < 30.0 -> "Overweight"
        else -> "Obese"
    }
}