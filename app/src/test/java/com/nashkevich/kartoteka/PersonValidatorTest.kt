package com.nashkevich.kartoteka

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class PersonValidatorTest {
    private val today = LocalDate.of(2026, 12, 30)
    private val valid = PersonForm()
        .with(Field.FIRST_NAME, "Łucja")
        .with(Field.LAST_NAME, "Nowak-Żółć")
        .with(Field.BIRTH_DATE, "29.02.2000")
        .with(Field.PHONE, "+48 600-700-800")
        .with(Field.EMAIL, "lucja.nowak@example.com")
        .with(Field.ADDRESS, "ul. Długa 1/2, 50-001 Wrocław")

    private fun errorOf(field: Field, value: String) = validate(valid.with(field, value), today)[field]

    @Test
    fun `accepts correct data`() = assertEquals(emptyMap<Field, FieldError>(), validate(valid, today))

    @Test
    fun `every field is required`() {
        assertEquals(Field.entries.associateWith { FieldError.REQUIRED }, validate(PersonForm(), today))
        Field.entries.forEach { assertEquals(it.name, FieldError.REQUIRED, errorOf(it, "   ")) }
    }

    @Test
    fun `names reject digits and symbols`() {
        listOf("Jan1", "J@n", "-", "<b>").forEach {
            assertEquals(it, FieldError.NAME, errorOf(Field.FIRST_NAME, it))
            assertEquals(it, FieldError.NAME, errorOf(Field.LAST_NAME, it))
        }
        listOf("O'Connor", "Anna Maria", "Ян").forEach { assertEquals(it, null, errorOf(Field.LAST_NAME, it)) }
    }

    @Test
    fun `date must exist`() {
        listOf("31.02.2000", "29.02.2001", "2000-01-01", "1.1.2000", "abc").forEach {
            assertEquals(it, FieldError.DATE_FORMAT, errorOf(Field.BIRTH_DATE, it))
        }
    }

    @Test
    fun `date must be between 1900 and today`() {
        assertEquals(null, errorOf(Field.BIRTH_DATE, "30.12.2026"))
        assertEquals(FieldError.DATE_FUTURE, errorOf(Field.BIRTH_DATE, "31.12.2026"))
        assertEquals(null, errorOf(Field.BIRTH_DATE, "01.01.1900"))
        assertEquals(FieldError.DATE_TOO_OLD, errorOf(Field.BIRTH_DATE, "31.12.1899"))
    }

    @Test
    fun `phone needs 9 to 15 digits`() {
        listOf("600700800", "(71) 123 45 67", "+123456789012345").forEach {
            assertEquals(it, null, errorOf(Field.PHONE, it))
        }
        listOf("12345678", "1234567890123456", "60070080a", "600+700800", "++48600700800").forEach {
            assertEquals(it, FieldError.PHONE, errorOf(Field.PHONE, it))
        }
    }

    @Test
    fun `email must have a correct form`() {
        listOf("a+b@mail.example.pl", "x_1@example.com").forEach { assertEquals(it, null, errorOf(Field.EMAIL, it)) }
        listOf("jan", "jan@", "@example.com", "jan@example", "jan nowak@example.com", "jan@@example.com", "jan..n@example.com", "jan@example..com")
            .forEach { assertEquals(it, FieldError.EMAIL, errorOf(Field.EMAIL, it)) }
    }

    @Test
    fun `text length is limited`() {
        assertEquals(null, errorOf(Field.FIRST_NAME, "a".repeat(50)))
        assertEquals(FieldError.TOO_LONG, errorOf(Field.FIRST_NAME, "a".repeat(51)))
        assertEquals(null, errorOf(Field.ADDRESS, "a".repeat(200)))
        assertEquals(FieldError.TOO_LONG, errorOf(Field.ADDRESS, "a".repeat(201)))
    }

    @Test
    fun `normalises values before saving`() {
        val person = toPerson(valid.with(Field.FIRST_NAME, "  Anna   Maria ").with(Field.EMAIL, " Anna@Example.com "))
        assertEquals("Anna Maria", person.firstName)
        assertEquals("anna@example.com", person.email)
        assertEquals("+48600700800", person.phone)
        assertEquals(LocalDate.of(2000, 2, 29), person.birthDate)
    }
}
