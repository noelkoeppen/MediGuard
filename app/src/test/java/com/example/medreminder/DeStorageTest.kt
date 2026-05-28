// written by Sonnet 4.6
package com.example.medreminder

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.medreminder.data.DeStorage
import com.example.medreminder.data.Medication
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Anforderung 2b – Device Encrypted (DE) Storage
 *
 * Prüft:
 * - saveMedication speichert Alarmzeit und Status korrekt
 * - getMedicationSchedule gibt Triple(hour, minute, enabled) zurück
 * - getMedicationSchedule gibt null für unbekannte ID zurück
 * - getMedicationIds enthält gespeicherte IDs
 * - setEnabled ändert nur den Status, nicht die Zeit
 * - deleteMedication entfernt Eintrag vollständig
 * - nextId gibt jedes Mal eine neue, größere ID zurück
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30])
class DeStorageTest {

    private lateinit var storage: DeStorage

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        storage = DeStorage(context)
    }

    @Test
    fun `saveMedication speichert Uhrzeit und Status`() {
        val med = Medication(id = 1, name = "Test", dosage = "", timeHour = 8, timeMinute = 30, isEnabled = true)
        storage.saveMedication(med)

        val result = storage.getMedicationSchedule(1)
        assertNotNull(result)
        assertEquals(8, result!!.first)
        assertEquals(30, result.second)
        assertEquals(true, result.third)
    }

    @Test
    fun `getMedicationSchedule gibt null zurueck fuer unbekannte ID`() {
        assertNull(storage.getMedicationSchedule(999))
    }

    @Test
    fun `getMedicationIds enthaelt gespeicherte ID`() {
        val med = Medication(id = 7, name = "Test", dosage = "", timeHour = 10, timeMinute = 0)
        storage.saveMedication(med)

        assertTrue(7 in storage.getMedicationIds())
    }

    @Test
    fun `setEnabled aendert nur den Aktivierungsstatus`() {
        storage.saveMedication(
            Medication(id = 2, name = "Test", dosage = "", timeHour = 9, timeMinute = 15, isEnabled = true)
        )
        storage.setEnabled(2, false)

        val result = storage.getMedicationSchedule(2)!!
        assertEquals(false, result.third)  // Status jetzt false
        assertEquals(9, result.first)      // Stunde unverändert
        assertEquals(15, result.second)    // Minute unverändert
    }

    @Test
    fun `deleteMedication entfernt ID und Zeitdaten`() {
        storage.saveMedication(
            Medication(id = 3, name = "Test", dosage = "", timeHour = 7, timeMinute = 0)
        )
        storage.deleteMedication(3)

        assertTrue(3 !in storage.getMedicationIds())
        assertNull(storage.getMedicationSchedule(3))
    }

    @Test
    fun `nextId liefert jedes Mal eine andere ID`() {
        val id1 = storage.nextId()
        val id2 = storage.nextId()
        val id3 = storage.nextId()

        assertTrue("IDs müssen aufsteigend sein", id2 > id1 && id3 > id2)
    }

    @Test
    fun `mehrere Medikamente stören sich nicht gegenseitig`() {
        storage.saveMedication(Medication(id = 10, name = "A", dosage = "", timeHour = 8, timeMinute = 0))
        storage.saveMedication(Medication(id = 11, name = "B", dosage = "", timeHour = 20, timeMinute = 0))

        assertEquals(8,  storage.getMedicationSchedule(10)!!.first)
        assertEquals(20, storage.getMedicationSchedule(11)!!.first)
    }
}
