package models


/** Table: User (id, name, email, gender, height, current weight) */
data class User(
    val id: Int,
    var name: String,
    var email: String,
    var gender: String,
    var heightCm: Double,
    var currentWeightKg: Double
)