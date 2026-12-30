package com.nashkevich.kartoteka

import java.time.LocalDate

data class Person(
    val id: Long = 0,
    val firstName: String,
    val lastName: String,
    val birthDate: LocalDate,
    val phone: String,
    val email: String,
    val address: String,
) {
    val fullName: String get() = "$firstName $lastName"
}

enum class Field { FIRST_NAME, LAST_NAME, BIRTH_DATE, PHONE, EMAIL, ADDRESS }

data class PersonForm(private val values: Map<Field, String> = emptyMap()) {
    operator fun get(field: Field): String = values[field].orEmpty()

    fun with(field: Field, value: String) = PersonForm(values + (field to value))
}
