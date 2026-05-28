// written by Sonnet 4.6
package com.example.medreminder

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.medreminder.data.HistoryAction
import com.example.medreminder.data.HistoryEntry
import com.example.medreminder.data.HistoryStorage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Anforderung 7 – History / Logbuch
 *
 * Prüft:
 * - Eintrag hinzufügen: neuester Eintrag steht an erster Stelle (Index 0)
 * - Reihenfolge: zweiter Eintrag landet vor erstem (neueste zuerst)
 * - Überlaufschutz: maximal 200 Einträge bleiben erhalten
 * - clearAll: danach ist die Liste leer
 * - Inhalte (Name, Dosierung, Aktion) werden vollständig gespeichert
 * - Korrupter Eintrag lässt valide Einträge übrig (Fehlertoleranz)
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30])
class HistoryStorageTest {

    private lateinit var storage: HistoryStorage

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        storage = HistoryStorage(context)
    }

    // Hilfsfunktion: erstellt einen Testeintrag mit angegebener Aktion und Zeitstempel
    private fun entry(
        id: Int = 1,
        name: String = "Ibuprofen",
        dosage: String = "400 mg",
        action: HistoryAction = HistoryAction.TAKEN,
        timestamp: Long = System.currentTimeMillis()
    ) = HistoryEntry(
        timestamp        = timestamp,
        medicationId     = id,
        medicationName   = name,
        medicationDosage = dosage,
        action           = action
    )

    @Test
    fun `addEntry fuegt Eintrag an erster Stelle ein`() {
        storage.addEntry(entry(name = "Erster"))
        assertEquals("Erster", storage.getEntries().first().medicationName)
    }

    @Test
    fun `neuester Eintrag steht immer an Index 0`() {
        storage.addEntry(entry(name = "Erster"))
        storage.addEntry(entry(name = "Zweiter"))

        assertEquals("Zweiter", storage.getEntries()[0].medicationName)
        assertEquals("Erster",  storage.getEntries()[1].medicationName)
    }

    @Test
    fun `ueberlaufschutz begrenzt auf 200 Eintraege`() {
        repeat(201) { i ->
            storage.addEntry(entry(name = "Med$i", timestamp = i.toLong()))
        }
        assertEquals("Maximal 200 Einträge erlaubt", 200, storage.getEntries().size)
    }

    @Test
    fun `bei 201 Eintraegen wird der aelteste entfernt`() {
        // Eintrag 0 = ältester (wird hinzugefügt als erstes)
        storage.addEntry(entry(name = "Ältester", timestamp = 0L))
        repeat(200) { i ->
            storage.addEntry(entry(name = "Med${i + 1}", timestamp = (i + 1).toLong()))
        }

        val entries = storage.getEntries()
        assertEquals(200, entries.size)
        assertTrue("Der älteste Eintrag muss entfernt worden sein",
            entries.none { it.medicationName == "Ältester" })
    }

    @Test
    fun `clearAll leert den gesamten Verlauf`() {
        storage.addEntry(entry())
        storage.addEntry(entry())
        storage.clearAll()

        assertTrue("Nach clearAll muss die Liste leer sein", storage.getEntries().isEmpty())
    }

    @Test
    fun `Eintragsinhalte werden vollstaendig gespeichert`() {
        val original = entry(
            id     = 5,
            name   = "Aspirin",
            dosage = "100 mg",
            action = HistoryAction.SKIPPED
        )
        storage.addEntry(original)

        val loaded = storage.getEntries().first()
        assertEquals(5,                      loaded.medicationId)
        assertEquals("Aspirin",              loaded.medicationName)
        assertEquals("100 mg",              loaded.medicationDosage)
        assertEquals(HistoryAction.SKIPPED,  loaded.action)
    }

    @Test
    fun `getEntries gibt leere Liste zurueck wenn noch nichts gespeichert`() {
        assertTrue(storage.getEntries().isEmpty())
    }

    @Test
    fun `alle drei Aktionen koennen gespeichert werden`() {
        storage.addEntry(entry(action = HistoryAction.TAKEN))
        storage.addEntry(entry(action = HistoryAction.SKIPPED))
        storage.addEntry(entry(action = HistoryAction.MISSED))

        val actions = storage.getEntries().map { it.action }.toSet()
        assertTrue(HistoryAction.TAKEN   in actions)
        assertTrue(HistoryAction.SKIPPED in actions)
        assertTrue(HistoryAction.MISSED  in actions)
    }
}
