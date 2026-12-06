package service

import models.User
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReportAPITest {
    private lateinit var users: UserAPI
    private lateinit var workouts: WorkoutAPI
    private lateinit var exercises: WeightExerciseAPI
    private lateinit var reports: ReportAPI
    private lateinit var ann: User
    private lateinit var bob: User

    @BeforeTest
    fun setup() {
        users = UserAPI()
        workouts = WorkoutAPI()
        exercises = WeightExerciseAPI() // 1 Bench Press 6.0, 2 Squat 8.0, 3 Deadlift 9.0 kcal/min
        reports = ReportAPI(users, workouts, exercises)
        ann = users.createUser("Ann", "ann@x.com", "Female", 165.0, 60.0).also { users.add(it) }
        bob = users.createUser("Bob", "bob@x.com", "Male", 180.0, 80.0).also { users.add(it) }
    }

    private fun log(user: User, exerciseId: Int, sets: Int, reps: Int, weight: Double, minutes: Int) =
        workouts.log(user.id, exerciseId, sets, reps, weight, minutes, 60)

    @Test
    fun `caloriesFor uses the exercise's calories per minute`() {
        assertEquals(160.0, reports.caloriesFor(log(ann, 2, 3, 10, 50.0, 20)))   // Squat 8 x 20
    }

    @Test
    fun `caloriesFor is 0 if the exercise no longer exists`() {
        assertEquals(0.0, reports.caloriesFor(log(ann, 99, 3, 10, 50.0, 20)))
    }

    @Test
    fun `totalsFor adds up all of a user's workouts`() {
        log(ann, 1, 3, 10, 40.0, 10)   // 30 reps, 1200 kg volume, 60 kcal
        log(ann, 2, 4, 5, 60.0, 20)    // 20 reps, 1200 kg volume, 160 kcal
        log(bob, 3, 5, 5, 100.0, 30)   // Bob's, must not be counted

        val t = reports.totalsFor(ann)
        assertEquals(2, t.workouts)
        assertEquals(7, t.totalSets)
        assertEquals(50, t.totalReps)
        assertEquals(2400.0, t.totalVolumeKg)
        assertEquals(30, t.totalMinutes)
        assertEquals(220.0, t.totalCalories)
    }

    @Test
    fun `totalsFor a user with no workouts is all zeros`() {
        val t = reports.totalsFor(ann)
        assertEquals(0, t.workouts)
        assertEquals(0.0, t.totalCalories)
    }

    @Test
    fun `leaderboard is sorted by calories, highest first`() {
        log(ann, 1, 3, 10, 40.0, 10)   // 60 kcal
        log(bob, 3, 5, 5, 100.0, 30)   // 270 kcal
        assertEquals(listOf("Bob", "Ann"), reports.allUserTotals().map { it.user.name })
    }

    @Test
    fun `leaderboard is empty when there are no users`() {
        assertTrue(ReportAPI(UserAPI(), workouts, exercises).allUserTotals().isEmpty())
    }

    @Test
    fun `most popular exercises are counted and sorted, unused ones left out`() {
        log(ann, 2, 1, 1, 0.0, 1)
        log(bob, 2, 1, 1, 0.0, 1)
        log(ann, 1, 1, 1, 0.0, 1)
        val result = reports.mostPopularExercises()
        assertEquals(listOf("Squat" to 2, "Bench Press" to 1), result.map { it.exercise.name to it.timesLogged })
    }

    @Test
    fun `personal bests keep the heaviest weight per exercise`() {
        log(ann, 2, 3, 5, 60.0, 10)
        log(ann, 2, 3, 5, 80.0, 10)
        log(ann, 1, 3, 5, 40.0, 10)
        log(bob, 2, 3, 5, 200.0, 10)   // Bob's, must not count for Ann
        log(ann, 99, 3, 5, 500.0, 10)  // unknown exercise, left out
        val bests = reports.personalBests(ann)
        assertEquals(listOf("Bench Press" to 40.0, "Squat" to 80.0), bests.map { it.exercise.name to it.bestWeightKg })
    }

    @Test
    fun `bmi is weight over height in metres squared, to 1 decimal`() {
        assertEquals(22.0, reports.bmi(ann))   // 60 / 1.65^2 = 22.04
        assertEquals(24.7, reports.bmi(bob))   // 80 / 1.80^2 = 24.69
    }

    @Test
    fun `bmi categories use the standard limits`() {
        assertEquals("Underweight", reports.bmiCategory(18.4))
        assertEquals("Healthy", reports.bmiCategory(18.5))
        assertEquals("Healthy", reports.bmiCategory(24.9))
        assertEquals("Overweight", reports.bmiCategory(25.0))
        assertEquals("Overweight", reports.bmiCategory(29.9))
        assertEquals("Obese", reports.bmiCategory(30.0))
    }
}