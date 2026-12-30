package com.nashkevich.kartoteka

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.time.LocalDate

class PersonDatabase(context: Context, name: String? = "people.db") : SQLiteOpenHelper(context, name, null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE people (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                first_name TEXT NOT NULL,
                last_name TEXT NOT NULL,
                birth_date TEXT NOT NULL,
                phone TEXT NOT NULL,
                email TEXT NOT NULL,
                address TEXT NOT NULL,
                UNIQUE (first_name, last_name, birth_date, phone)
            )
            """.trimIndent(),
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    /** Returns false when the same person is already stored. */
    fun add(person: Person): Boolean {
        val values = ContentValues().apply {
            put("first_name", person.firstName)
            put("last_name", person.lastName)
            put("birth_date", person.birthDate.toString())
            put("phone", person.phone)
            put("email", person.email)
            put("address", person.address)
        }
        return try {
            writableDatabase.insertOrThrow("people", null, values)
            true
        } catch (_: SQLiteConstraintException) {
            false
        }
    }

    fun all(): List<Person> =
        readableDatabase.rawQuery(
            "SELECT id, first_name, last_name, birth_date, phone, email, address FROM people " +
                "ORDER BY last_name COLLATE LOCALIZED, first_name COLLATE LOCALIZED, id",
            null,
        ).use { row ->
            buildList {
                while (row.moveToNext()) {
                    add(
                        Person(
                            id = row.getLong(0),
                            firstName = row.getString(1),
                            lastName = row.getString(2),
                            birthDate = LocalDate.parse(row.getString(3)),
                            phone = row.getString(4),
                            email = row.getString(5),
                            address = row.getString(6),
                        ),
                    )
                }
            }
        }

    fun delete(id: Long): Boolean = writableDatabase.delete("people", "id = ?", arrayOf(id.toString())) == 1
}
