package com.nashkevich.kartoteka

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class KartotekaAppTest {
    @get:Rule
    val compose = createEmptyComposeRule()
    private lateinit var activity: ActivityScenario<MainActivity>

    @Before
    fun start() {
        InstrumentationRegistry.getInstrumentation().targetContext.deleteDatabase("people.db")
        activity = ActivityScenario.launch(MainActivity::class.java)
    }

    @After
    fun stop() = activity.close()

    private fun tap(text: String) = compose.onNode(hasText(text) and hasClickAction()).performClick()

    private fun type(label: String, value: String) =
        compose.onNode(hasText(label) and hasSetTextAction()).performScrollTo().performTextInput(value)

    private fun save() = compose.onNodeWithText("Zapisz").performScrollTo().performClick()

    private fun waitFor(text: String) =
        compose.waitUntil(5_000) { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }

    private fun fillForm() {
        type("Imię", "Jan")
        type("Nazwisko", "Kowalski")
        type("Data urodzenia", "17.05.1990")
        type("Numer telefonu", "600 700 800")
        type("E-mail", "jan@example.com")
        type("Adres", "ul. Długa 1, Wrocław")
    }

    private fun addPerson() {
        tap("Dodaj")
        fillForm()
        save()
        waitFor("Jan Kowalski")
    }

    @Test
    fun buttonsAndTabsOpenTheSameScreens() {
        listOf("Dodaj osobę" to "Dodaj", "Wyświetl listę danych" to "Lista", "Usuń osobę" to "Usuń").forEach { (button, tab) ->
            val marker = if (tab == "Dodaj") "Zapisz" else "Lista jest pusta"
            tap(button)
            waitFor(marker)
            compose.onNodeWithContentDescription("Wstecz").performClick()
            waitFor("Wybierz, co chcesz zrobić")
            tap(tab)
            waitFor(marker)
            pressBack()
            waitFor("Wybierz, co chcesz zrobić")
        }
    }

    @Test
    fun addedPersonIsOnTheListAfterRestart() {
        addPerson()
        activity.close()
        activity = ActivityScenario.launch(MainActivity::class.java)
        waitFor("Zapisana 1 osoba")
        tap("Lista")
        waitFor("Jan Kowalski")
        listOf("Data urodzenia: 17.05.1990", "Numer telefonu: 600700800", "E-mail: jan@example.com", "Adres: ul. Długa 1, Wrocław")
            .forEach { compose.onNodeWithText(it).assertIsDisplayed() }
    }

    @Test
    fun emptyFormShowsAnErrorForEveryField() {
        tap("Dodaj")
        save()
        assertEquals(6, compose.onAllNodesWithText("Pole jest wymagane", useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    @Test
    fun duplicateIsRejectedAndTheFormIsKept() {
        addPerson()
        tap("Dodaj")
        fillForm()
        save()
        waitFor("Ta osoba jest już na liście")
        compose.onNodeWithText("jan@example.com").assertExists()
    }

    @Test
    fun deletingNeedsConfirmation() {
        addPerson()
        tap("Usuń")
        compose.onNodeWithContentDescription("Usuń: Jan Kowalski").performClick()
        tap("Anuluj")
        compose.onNodeWithText("Jan Kowalski").assertIsDisplayed()

        compose.onNodeWithContentDescription("Usuń: Jan Kowalski").performClick()
        compose.onAllNodesWithText("Usuń").let { nodes -> nodes[nodes.fetchSemanticsNodes().lastIndex].performClick() }
        waitFor("Lista jest pusta")
    }

    @Test
    fun rotationKeepsTheScreenAndTheTypedData() {
        tap("Dodaj")
        type("Imię", "Jan")
        activity.recreate()
        compose.onNodeWithText("Jan").assertExists()
    }
}
