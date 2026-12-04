package models

import java.time.LocalDate

/**
 * Table: User-WeightExercise (many-to-many link with its own primary key).
 * One row = one logged workout: a user did an exercise on a date.
 */
data class UserWeightExercise(
    val workoutId: Int,          // PK
    val userId: Int,             // FK -> User
    val exerciseId: Int,         // FK -> WeightExercise
    val workoutDate: LocalDate,  // system date when logged
    var sets: Int,
    var reps: Int,
    var weightKg: Double,
    var durationMinutes: Int,
    var restSeconds: Int
)