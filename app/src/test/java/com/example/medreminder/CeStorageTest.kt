// written by Sonnet 4.6
package com.example.medreminder

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.medreminder.data.CeStorage
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Anforderung 2a – Credential Encrypted (CE) Storage
 *
 * Prüft:
 * - Medikamentenname korrekt gespeichert und ausgelesen
 * - Dosierung korrekt gespeichert und ausgelesen
 * - Fallback "Unbekannt" wenn kein Name vorhanden
 * - Leerer String als Fallback wenn keine Dosierung vorhanden
 * - deleteMedication entfernt Name und Dosierung vollständig
 * - Mehrere Medikamente überschreiben sich nicht gegenseitig
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30])
class CeStorageTest {

    private lateinit var storage: CeStorage

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        storage = CeStorage(context)
    }

    @Test
    fun `saveName und getName liefern denselben Wert zurueck`() {
        storage.saveName(1, "Ibuprofen")
        assertEquals("Ibuprofen", storage.getName(1))
    }

    @Test
    fun `getName gibt Unbekannt zurueck wenn kein Name gespeichert`() {
        // ID 99 wurde nie gespeichert
        assertEquals("Unbekannt", storage.getName(99))
    }

    @Test
    fun `saveDosage und getDosage liefern denselben Wert zurueck`() {
        storage.saveDosage(1, "400 mg")
        assertEquals("400 mg", storage.getDosage(1))
    }

    @Test
    fun `getDosage gibt leeren String zurueck wenn keine Dosierung gespeichert`() {
        assertEquals("", storage.getDosage(99))
    }

    @Test
    fun `deleteMedication entfernt Name und Dosierung`() {
        storage.saveName(5, "Aspirin")
        storage.saveDosage(5, "100 mg")
        storage.deleteMedication(5)

        assertEquals("Unbekannt", storage.getName(5))
        assertEquals("", storage.getDosage(5))
    }

    @Test
    fun `verschiedene IDs ueberschreiben sich nicht`() {
        storage.saveName(1, "Ibuprofen")
        storage.saveName(2, "Paracetamol")

        assertEquals("Ibuprofen", storage.getName(1))
        assertEquals("Paracetamol", storage.getName(2))
    }

    @Test
    fun `Name kann ueberschrieben werden`() {
        storage.saveName(1, "AlterName")
        storage.saveName(1, "NeuerName")
        assertEquals("NeuerName", storage.getName(1))
    }
}
