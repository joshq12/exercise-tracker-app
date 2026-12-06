import utils.useColor
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Drives the real menus by "typing" input lines and checking what is printed.
 * The menus share one UserAPI/WorkoutAPI, so each test cleans up after itself.
 */
class MenuTest {
    private val originalIn = System.`in`
    private val originalOut = System.out

    @BeforeTest
    fun setup() {
        useColor = false // plain text is easier to check
    }

    @AfterTest
    fun tearDown() {
        System.setIn(originalIn)
        System.setOut(originalOut)
        useColor = true
        api.all().forEach { api.delete(it.id) }
        workoutAPI.all().forEach { workoutAPI.delete(it.workoutId) }
    }

    /** Runs main() with the given lines typed in and returns everything printed. */
    private fun run(vararg lines: String): String {
        System.setIn(ByteArrayInputStream((lines.joinToString("\n") + "\n").toByteArray()))
        val out = ByteArrayOutputStream()
        System.setOut(PrintStream(out, true))
        main()
        System.setOut(originalOut)
        return out.toString()
    }

    /** Saves a user directly (not through the menu) and returns their ID as typed text. */
    private fun savedUser(name: String = "Ann", email: String = "ann@x.com"): String {
        val user = api.createUser(name, email, "Female", 165.0, 60.0)
        api.add(user)
        return user.id.toString()
    }

    // Typed answers for adding a user (cm height, then save).
    private fun addUserInput(name: String, email: String) =
        arrayOf("1", name, email, "2", "1", "165", "60", "s")

    @Test
    fun `quit straight away`() {
        val out = run("0")
        assertContains(out, "=== Exercise Tracker ===")
        assertContains(out, "Goodbye!")
    }

    @Test
    fun `end of input also quits`() {
        assertContains(run(), "Goodbye!")
    }

    @Test
    fun `invalid menu option`() {
        assertContains(run("9", "0"), "Invalid option.")
    }

    @Test
    fun `add a user with bad input first, then list users`() {
        val out = run(
            "1",
            "", "Ann",                       // empty name rejected
            "bad", "ann@x.com",              // bad email rejected
            "3", "2",                        // bad gender option
            "7", "1", "abc", "165",          // bad unit, then bad number
            "10", "60",                      // weight too low
            "x", "s",                        // bad save choice
            "2", "0"
        )
        assertContains(out, "Name cannot be empty.")
        assertContains(out, "doesn't look like a valid email")
        assertContains(out, "Please type 1 or 2.")
        assertContains(out, "Please enter a number between")
        assertContains(out, "Please type S or D.")
        assertContains(out, "Saved with ID")
        assertEquals(1, api.all().size)
        assertEquals("Female", api.all()[0].gender)
    }

    @Test
    fun `height in feet and inches is converted to cm`() {
        run("1", "Bob", "bob@x.com", "1", "2", "5", "10", "80", "s", "0")
        assertEquals(177.8, api.all()[0].heightCm)
    }

    @Test
    fun `discarding a user saves nothing`() {
        val out = run("1", "Ann", "ann@x.com", "2", "1", "165", "60", "d", "0")
        assertContains(out, "Discarded.")
        assertTrue(api.all().isEmpty())
    }

    @Test
    fun `duplicate email is refused`() {
        val out = run(*addUserInput("Ann", "ann@x.com"), "1", "Ann2", "ann@x.com", "other@x.com", "2", "1", "165", "60", "s", "0")
        assertContains(out, "already used by another user")
        assertEquals(2, api.all().size)
    }

    @Test
    fun `list and delete when there are no users`() {
        val out = run("2", "3", "0")
        assertEquals(2, Regex("No users saved yet.").findAll(out).count())
    }

    @Test
    fun `delete a user, cancel a delete and use a wrong ID`() {
        val ann = savedUser()
        val out = run(
            "3", "999",           // wrong ID
            "3", ann, "n",        // cancel
            "3", ann, "y",        // delete
            "0"
        )
        assertContains(out, "No user with that ID.")
        assertContains(out, "Cancelled.")
        assertContains(out, "Deleted (and 0 workout(s)")
        assertTrue(api.all().isEmpty())
    }

    @Test
    fun `workout menu with no users or workouts`() {
        val out = run("4", "1", "2", "3", "4", "5", "9", "0", "0")
        assertContains(out, "=== Workouts ===")
        assertContains(out, "Add a user first.")
        assertContains(out, "No workouts logged.")
        assertContains(out, "Invalid option.")
    }

    @Test
    fun `log, list, update and delete a workout`() {
        val ann = savedUser()
        val existing = workoutAPI.log(ann.toInt(), 1, 1, 1, 0.0, 1, 0) // so we know the next workout ID
        val w = (existing.workoutId + 1).toString()
        workoutAPI.delete(existing.workoutId)
        val out = run(
            "4",
            "1", "999", ann, "99", "2", "0", "4", "8", "60", "30", "90",   // log (bad user, bad exercise, bad sets)
            "2",                                                          // list all
            "3", ann,                                                     // list for user
            "4", "999",                                                   // update with wrong ID
            "4", w, "5", "5", "70", "35", "120",                          // update
            "5", w, "n",                                                  // cancel delete
            "5", w, "y",                                                  // delete
            "0", "0"
        )
        assertContains(out, "No user with that ID.")
        assertContains(out, "No exercise with that ID.")
        assertContains(out, "Please enter a whole number between")
        assertContains(out, "Logged: #$w")
        assertContains(out, "Ann - Squat: 4 x 8 @ 60.0 kg")
        assertContains(out, "Estimated calories burned: 240")
        assertContains(out, "--- Workouts for Ann ---")
        assertContains(out, "No workout with that ID.")
        assertContains(out, "Updated: #$w")
        assertContains(out, "5 x 5 @ 70.0 kg")
        assertContains(out, "Cancelled.")
        assertTrue(workoutAPI.all().isEmpty())
    }

    @Test
    fun `deleting a user also deletes their workouts`() {
        val ann = savedUser()
        val out = run("4", "1", ann, "1", "3", "10", "50", "20", "60", "0", "3", ann, "y", "0")
        assertContains(out, "Deleted (and 1 workout(s)")
        assertTrue(workoutAPI.all().isEmpty())
    }

    @Test
    fun `list and add exercises`() {
        val out = run("4", "6", "7", "", "Lunge", "Legs", "Dumbbell", "Beginner", "5", "6", "0", "0")
        assertContains(out, "Bench Press")
        assertContains(out, "This cannot be empty.")
        assertContains(out, "Added with ID")
        assertContains(out, "Lunge - Legs")
    }
    @Test
    fun `input ending in the middle of a question quits instead of looping forever`() {
        val out = run("1", "Ann")          // input stops while the app is asking for the email
        assertContains(out, "Input ended. Goodbye!")
        assertTrue(api.all().isEmpty())
    }

    @Test
    fun `input ending inside the workout menu also quits`() {
        savedUser()
        val out = run("4", "1")            // input stops while the app is asking for a user ID
        assertContains(out, "Input ended. Goodbye!")
    }
}