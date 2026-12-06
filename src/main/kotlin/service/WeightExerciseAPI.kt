package service

import models.WeightExercise

class WeightExerciseAPI {
    private val exercises = mutableListOf<WeightExercise>()
    private var nextId = 1

    init {
        add("Bench Press", "Chest", "Barbell", "Intermediate", 6.0)
        add("Squat", "Legs", "Barbell", "Intermediate", 8.0)
        add("Deadlift", "Back", "Barbell", "Advanced", 9.0)
        add("Shoulder Press", "Shoulders", "Dumbbell", "Beginner", 5.0)
        add("Bicep Curl", "Arms", "Dumbbell", "Beginner", 4.0)
    }

    fun add(
        name: String,
        muscleGroup: String,
        equipment: String,
        difficultyLevel: String,
        caloriesPerMin: Double
    ): WeightExercise {
        val exercise = WeightExercise(nextId++, name, muscleGroup, equipment, difficultyLevel, caloriesPerMin)
        exercises.add(exercise)
        return exercise
    }

    fun all(): List<WeightExercise> = exercises.toList()

    fun findById(id: Int): WeightExercise? = exercises.find { it.id == id }
}
