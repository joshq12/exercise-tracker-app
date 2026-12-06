package service

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class WeightExerciseAPITest {
    private lateinit var api: WeightExerciseAPI

    @BeforeTest
    fun setup() {
        api = WeightExerciseAPI()
    }

    @Test
    fun `starts with five exercises numbered 1 to 5`() {
        assertEquals(5, api.all().size)
        assertEquals(listOf(1, 2, 3, 4, 5), api.all().map { it.id })
    }

    @Test
    fun `starter exercises have sensible values`() {
        val squat = assertNotNull(api.all().find { it.name == "Squat" })
        assertEquals("Legs", squat.muscleGroup)
        assertEquals("Barbell", squat.equipment)
        assertEquals(8.0, squat.caloriesPerMin)
    }

    @Test
    fun `add gives the next ID and stores all details`() {
        val lunge = api.add("Lunge", "Legs", "Dumbbell", "Beginner", 5.0)
        assertEquals(6, lunge.id)
        assertEquals("Lunge", lunge.name)
        assertEquals("Legs", lunge.muscleGroup)
        assertEquals("Dumbbell", lunge.equipment)
        assertEquals("Beginner", lunge.difficultyLevel)
        assertEquals(5.0, lunge.caloriesPerMin)
        assertEquals(6, api.all().size)
    }

    @Test
    fun `findById returns the exercise or null`() {
        assertEquals("Bench Press", api.findById(1)?.name)
        assertNull(api.findById(0))
        assertNull(api.findById(99))
    }
}