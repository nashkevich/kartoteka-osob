package com.nashkevich.kartoteka

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.time.LocalDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PersonDatabaseTest {
    private val database = PersonDatabase(InstrumentationRegistry.getInstrumentation().targetContext, name = null)
    private val jan = Person(
        firstName = "Jan",
        lastName = "Kowalski",
        birthDate = LocalDate.of(1990, 5, 17),
        phone = "+48600700800",
        email = "jan@example.com",
        address = "ul. Długa 1, Wrocław",
    )

    @After
    fun close() = database.close()

    @Test
    fun storesAllFields() {
        assertTrue(database.add(jan))
        val saved = database.all().single()
        assertEquals(jan, saved.copy(id = 0))
    }

    @Test
    fun rejectsTheSamePersonTwice() {
        assertTrue(database.add(jan))
        assertFalse(database.add(jan.copy(email = "other@example.com")))
        assertTrue(database.add(jan.copy(phone = "111222333")))
        assertEquals(2, database.all().size)
    }

    @Test
    fun deletesOnlyTheChosenPerson() {
        database.add(jan)
        database.add(jan.copy(firstName = "Anna"))
        val anna = database.all().first { it.firstName == "Anna" }
        assertTrue(database.delete(anna.id))
        assertFalse(database.delete(anna.id))
        assertEquals(listOf("Jan"), database.all().map { it.firstName })
    }

    @Test
    fun treatsSqlInTextAsText() {
        val address = "x'); DROP TABLE people; --"
        assertTrue(database.add(jan.copy(address = address)))
        assertEquals(address, database.all().single().address)
    }
}
