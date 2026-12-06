package service

import models.User

class UserAPI {
    private val users = mutableListOf<User>()
    private var nextId = 1

    fun createUser(
        name: String,
        email: String,
        gender: String,
        heightCm: Double,
        currentWeightKg: Double
    ): User = User(nextId, name, email, gender, heightCm, currentWeightKg)

    fun add(user: User): Boolean {
        if (emailExists(user.email)) return false
        users.add(user)
        if (user.id >= nextId) nextId = user.id + 1
        return true
    }

    fun all(): List<User> = users.toList()

    fun findById(id: Int): User? = users.find { it.id == id }

    fun delete(id: Int): Boolean = users.removeIf { it.id == id }

    fun emailExists(email: String): Boolean =
        users.any { it.email.equals(email.trim(), ignoreCase = true) }

    /** Users whose name or email contains [text] (ignores case). */
    fun search(text: String): List<User> {
        val q = text.trim()
        return users.filter { it.name.contains(q, ignoreCase = true) || it.email.contains(q, ignoreCase = true) }
    }
}