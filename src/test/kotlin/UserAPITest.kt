package service

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UserAPITest {
    private lateinit var api: UserAPI

    @BeforeTest
    fun setup() {
        api = UserAPI()
    }

    private fun addUser(name: String, email: String) =
        api.createUser(name, email, "Male", 180.0, 80.0).also { api.add(it) }

    @Test
    fun `new API has no users`() {
        assertTrue(api.all().isEmpty())
    }

    @Test
    fun `createUser does not store the user until add is called`() {
        val user = api.createUser("Ann", "ann@x.com", "Female", 165.0, 60.0)
        assertTrue(api.all().isEmpty())
        assertTrue(api.add(user))
        assertEquals(listOf(user), api.all())
    }

    @Test
    fun `createUser keeps all the details given`() {
        val user = api.createUser("Ann", "ann@x.com", "Female", 165.0, 60.0)
        assertEquals("Ann", user.name)
        assertEquals("ann@x.com", user.email)
        assertEquals("Female", user.gender)
        assertEquals(165.0, user.heightCm)
        assertEquals(60.0, user.currentWeightKg)
    }

    @Test
    fun `IDs go up by one for each saved user`() {
        val first = addUser("Ann", "ann@x.com")
        val second = addUser("Bob", "bob@x.com")
        assertEquals(1, first.id)
        assertEquals(2, second.id)
    }

    @Test
    fun `discarded user does not use up an ID`() {
        api.createUser("Ann", "ann@x.com", "Female", 165.0, 60.0) // never added
        val saved = addUser("Bob", "bob@x.com")
        assertEquals(1, saved.id)
    }

    @Test
    fun `add rejects a duplicate email`() {
        addUser("Ann", "ann@x.com")
        val duplicate = api.createUser("Ann2", "ann@x.com", "Female", 165.0, 60.0)
        assertFalse(api.add(duplicate))
        assertEquals(1, api.all().size)
    }

    @Test
    fun `emailExists ignores case and spaces`() {
        addUser("Ann", "ann@x.com")
        assertTrue(api.emailExists("ann@x.com"))
        assertTrue(api.emailExists("ANN@X.COM"))
        assertTrue(api.emailExists("  ann@x.com  "))
        assertFalse(api.emailExists("bob@x.com"))
    }

    @Test
    fun `findById returns the user or null`() {
        val ann = addUser("Ann", "ann@x.com")
        assertEquals(ann, api.findById(ann.id))
        assertNull(api.findById(99))
    }

    @Test
    fun `delete removes only that user`() {
        val ann = addUser("Ann", "ann@x.com")
        val bob = addUser("Bob", "bob@x.com")
        assertTrue(api.delete(ann.id))
        assertNull(api.findById(ann.id))
        assertNotNull(api.findById(bob.id))
    }

    @Test
    fun `delete returns false for an unknown ID`() {
        assertFalse(api.delete(42))
    }

    @Test
    fun `IDs are not reused after a delete`() {
        val ann = addUser("Ann", "ann@x.com")
        api.delete(ann.id)
        val bob = addUser("Bob", "bob@x.com")
        assertEquals(2, bob.id)
    }

    @Test
    fun `all returns a snapshot that does not change later`() {
        addUser("Ann", "ann@x.com")
        val snapshot = api.all()
        addUser("Bob", "bob@x.com")
        assertEquals(1, snapshot.size)
        assertEquals(2, api.all().size)
    }
}
