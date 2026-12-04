package models


/** Table: WeightExercise (id, name, muscle_group, equipment, difficulty_level, calories_per_min) */
data class WeightExercise(
    val id: Int,
    var name: String,
    var muscleGroup: String,
    var equipment: String,
    var difficultyLevel: String,
    var caloriesPerMin: Double
)