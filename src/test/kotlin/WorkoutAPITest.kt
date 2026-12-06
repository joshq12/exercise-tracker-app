package service

import java.time.LocalDate
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WorkoutAPITest {
    private lateinit var api: WorkoutAPI

    @BeforeTest
    fun setup() {
        api = WorkoutAPI()
    }

    private fun log(userId: Int, exerciseId: Int = 1) =
        api.log(userId, exerciseId, sets = 3, reps = 10, weightKg = 50.0, durationMinutes = 20, restSeconds = 60)

    @Test
    fun `new API has no workouts`() {
        assertTrue(api.all().isEmpty())
    }

    @Test
    fun `log stores the workout with all its details`() {
        val w = api.log(userId = 1, exerciseId = 2, sets = 4, reps = 8, weightKg = 60.0, durationMinutes = 30, restSeconds = 90)
        assertEquals(listOf(w), api.all())
        assertEquals(1, w.userId)
        assertEquals(2, w.exerciseId)
        assertEquals(4, w.sets)
        assertEquals(8, w.reps)
        assertEquals(60.0, w.weightKg)
        assertEquals(30, w.durationMinutes)
        assertEquals(90, w.restSeconds)
    }

    @Test
    fun `log uses today's date`() {
        assertEquals(LocalDate.now(), log(1).workoutDate)
    }

    @Test
    fun `workout IDs go up by one`() {
        assertEquals(1, log(1).workoutId)
        assertEquals(2, log(1).workoutId)
        assertEquals(3, log(2).workoutId)
    }

    @Test
    fun `findById returns the workout or null`() {
        val w = log(1)
        assertEquals(w, api.findById(w.workoutId))
        assertNull(api.findById(99))
    }

    @Test
    fun `forUser returns only that user's workouts`() {
        val a1 = log(1)
        log(2)
        val a2 = log(1)
        assertEquals(listOf(a1, a2), api.forUser(1))
        assertTrue(api.forUser(3).isEmpty())
    }

    @Test
    fun `update changes the stored workout`() {
        val w = log(1)
        api.findById(w.workoutId)!!.sets = 5
        assertEquals(5, api.findById(w.workoutId)!!.sets)
    }

    @Test
    fun `delete removes only that workout`() {
        val first = log(1)
        val second = log(1)
        assertTrue(api.delete(first.workoutId))
        assertEquals(listOf(second), api.all())
    }

    @Test
    fun `delete returns false for an unknown ID`() {
        assertFalse(api.delete(42))
    }

    @Test
    fun `deleteForUser removes all of a user's workouts and returns how many`() {
        log(1); log(1); val other = log(2)
        assertEquals(2, api.deleteForUser(1))
        assertEquals(listOf(other), api.all())
    }

    @Test
    fun `deleteForUser returns 0 when the user has no workouts`() {
        log(1)
        assertEquals(0, api.deleteForUser(5))
        assertEquals(1, api.all().size)
    }
}