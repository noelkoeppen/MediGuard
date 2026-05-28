// written by Sonnet 4.6
package com.example.medreminder

import android.Manifest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit4.runners.AndroidJUnit4
import androidx.test.rule.GrantPermissionRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Anforderung 5 – Eingabemaske (Compose UI-Test)
 *
 * Läuft auf echtem Gerät oder Emulator (androidTest).
 *
 * Prüft:
 * - Eingabefeld "Name" ist im UI sichtbar
 * - Eingabefeld "Dosierung" ist im UI sichtbar
 * - Eingabefeld "Uhrzeit" ist im UI sichtbar
 * - Klick auf "Hinzufügen" ohne Namen zeigt Fehlermeldung
 * - Nach Fehlermeldung bleibt das Formular offen (kein Reset)
 * - Korrekter Name + Klick zeigt KEINE Fehlermeldung
 */
@RunWith(AndroidJUnit4::class)
class MedicationInputTest {

    // Benachrichtigungs-Berechtigung vorab erteilen (ab Android 13 / API 33 nötig),
    // damit kein System-Dialog die UI-Tests blockiert
    @get:Rule(order = 0)
    val permissionRule: GrantPermissionRule =
        GrantPermissionRule.grant(Manifest.permission.POST_NOTIFICATIONS)

    // Startet die echte MainActivity mit vollem Theme und ViewModel
    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun eingabefeld_name_ist_sichtbar() {
        composeTestRule.onNodeWithText("Name").assertIsDisplayed()
    }

    @Test
    fun eingabefeld_dosierung_ist_sichtbar() {
        composeTestRule.onNodeWithText("Dosierung (z. B. 400 mg)").assertIsDisplayed()
    }

    @Test
    fun eingabefeld_uhrzeit_ist_sichtbar() {
        composeTestRule.onNodeWithText("Uhrzeit").assertIsDisplayed()
    }

    @Test
    fun hinzufuegen_ohne_name_zeigt_fehlermeldung() {
        // Direkt auf "Hinzufügen" klicken ohne Namen einzugeben
        composeTestRule.onNodeWithText("Hinzufügen").performClick()

        composeTestRule
            .onNodeWithText("Name darf nicht leer sein")
            .assertIsDisplayed()
    }

    @Test
    fun hinzufuegen_mit_korrektem_namen_zeigt_keine_fehlermeldung() {
        composeTestRule.onNodeWithText("Name").performTextInput("Ibuprofen")
        composeTestRule.onNodeWithText("Hinzufügen").performClick()

        // Fehlermeldung darf NICHT erscheinen
        composeTestRule
            .onNodeWithText("Name darf nicht leer sein")
            .assertDoesNotExist()
    }

    @Test
    fun nach_fehlermeldung_kann_name_korrigiert_werden() {
        // 1. Leer abschicken → Fehler erscheint
        composeTestRule.onNodeWithText("Hinzufügen").performClick()
        composeTestRule.onNodeWithText("Name darf nicht leer sein").assertIsDisplayed()

        // 2. Namen eingeben → Fehlermeldung verschwindet (onValueChange setzt nameError = false)
        composeTestRule.onNodeWithText("Name").performTextInput("Aspirin")
        composeTestRule
            .onNodeWithText("Name darf nicht leer sein")
            .assertDoesNotExist()
    }

    @Test
    fun alle_drei_eingabefelder_sind_gleichzeitig_sichtbar() {
        composeTestRule.onNodeWithText("Name").assertIsDisplayed()
        composeTestRule.onNodeWithText("Dosierung (z. B. 400 mg)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Uhrzeit").assertIsDisplayed()
    }
}
