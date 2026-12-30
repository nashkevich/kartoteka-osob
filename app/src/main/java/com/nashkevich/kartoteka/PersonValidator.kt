package com.nashkevich.kartoteka

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

enum class FieldError { REQUIRED, TOO_LONG, NAME, DATE_FORMAT, DATE_FUTURE, DATE_TOO_OLD, PHONE, EMAIL }

val DATE_FORMAT: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT)
val MIN_BIRTH_DATE: LocalDate = LocalDate.of(1900, 1, 1)

private val NAME = Regex("""\p{L}[\p{L}\p{M} '’-]*""")
private val PHONE = Regex("""\+?\d{9,15}""")
private val PHONE_SEPARATORS = Regex("""[\s()-]""")
private val EMAIL = Regex("""[a-z0-9_%+-]+(\.[a-z0-9_%+-]+)*@([a-z0-9-]+\.)+[a-z]{2,}""")
private val MAX_LENGTH = mapOf(
    Field.FIRST_NAME to 50,
    Field.LAST_NAME to 50,
    Field.EMAIL to 254,
    Field.ADDRESS to 200,
)

fun validate(form: PersonForm, today: LocalDate = LocalDate.now()): Map<Field, FieldError> =
    Field.entries.mapNotNull { field -> errorOf(field, normalise(field, form[field]), today)?.let { field to it } }
        .toMap()

fun toPerson(form: PersonForm): Person {
    fun value(field: Field) = normalise(field, form[field])
    return Person(
        firstName = value(Field.FIRST_NAME),
        lastName = value(Field.LAST_NAME),
        birthDate = LocalDate.parse(value(Field.BIRTH_DATE), DATE_FORMAT),
        phone = value(Field.PHONE),
        email = value(Field.EMAIL),
        address = value(Field.ADDRESS),
    )
}

fun parseDate(text: String): LocalDate? =
    try {
        LocalDate.parse(text.trim(), DATE_FORMAT)
    } catch (_: DateTimeParseException) {
        null
    }

private fun normalise(field: Field, value: String): String {
    val text = value.trim().replace(Regex("""\s+"""), " ")
    return when (field) {
        Field.PHONE -> text.replace(PHONE_SEPARATORS, "")
        Field.EMAIL -> text.lowercase()
        else -> text
    }
}

private fun errorOf(field: Field, value: String, today: LocalDate): FieldError? = when {
    value.isEmpty() -> FieldError.REQUIRED
    value.length > (MAX_LENGTH[field] ?: Int.MAX_VALUE) -> FieldError.TOO_LONG
    else -> when (field) {
        Field.FIRST_NAME, Field.LAST_NAME -> FieldError.NAME.unless(NAME.matches(value))
        Field.BIRTH_DATE -> dateError(parseDate(value), today)
        Field.PHONE -> FieldError.PHONE.unless(PHONE.matches(value))
        Field.EMAIL -> FieldError.EMAIL.unless(EMAIL.matches(value))
        Field.ADDRESS -> null
    }
}

private fun dateError(date: LocalDate?, today: LocalDate): FieldError? = when {
    date == null -> FieldError.DATE_FORMAT
    date > today -> FieldError.DATE_FUTURE
    date < MIN_BIRTH_DATE -> FieldError.DATE_TOO_OLD
    else -> null
}

private fun FieldError.unless(valid: Boolean) = if (valid) null else this
