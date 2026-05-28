// written by Sonnet 4.6
package com.example.medreminder

import android.app.AlarmManager
import android.app.Application
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.example.medreminder.alarm.AlarmScheduler
import com.example.medreminder.alarm.BootReceiver
import com.example.medreminder.data.DeStorage
import com.example.medreminder.data.Medication
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Anforderung 1 – Direct Boot Support
 * Anforderung 6 – Status-Check: App erkennt Neustart via LOCKED_BOOT_COMPLETED
 *
 * Prüft:
 * - BootReceiver plant Alarme neu nach LOCKED_BOOT_COMPLETED
 * - BootReceiver plant Alarme neu nach BOOT_COMPLETED
 * - Deaktivierte Medikamente werden NICHT neu geplant
 * - Unbekannte Intents lösen KEINE Alarmplanung aus
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30]) // API 30 = kein SCHEDULE_EXACT_ALARM-Berechtigungscheck nötig
class DirectBootTest {

    private lateinit var context: Application

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    // Hilfsfunktion: speichert ein Medikament in DE-Storage und gibt die Anzahl
    // der danach geplanten Alarme zurück
    private fun alarmsAfterBoot(action: String, enabled: Boolean): Int {
        DeStorage(context).saveMedication(
            Medication(id = 1, name = "TestMed", dosage = "", timeHour = 8, timeMinute = 0, isEnabled = enabled)
        )
        BootReceiver().onReceive(context, Intent(action))
        return shadowOf(context.getSystemService(AlarmManager::class.java))
            .scheduledAlarms.size
    }

    @Test
    fun `LOCKED_BOOT_COMPLETED plant aktivierten Alarm neu`() {
        val count = alarmsAfterBoot(Intent.ACTION_LOCKED_BOOT_COMPLETED, enabled = true)
        assertTrue("Alarm muss nach LOCKED_BOOT_COMPLETED geplant sein", count > 0)
    }

    @Test
    fun `BOOT_COMPLETED plant aktivierten Alarm neu`() {
        val count = alarmsAfterBoot(Intent.ACTION_BOOT_COMPLETED, enabled = true)
        assertTrue("Alarm muss nach BOOT_COMPLETED geplant sein", count > 0)
    }

    @Test
    fun `deaktiviertes Medikament wird nach Boot nicht geplant`() {
        val count = alarmsAfterBoot(Intent.ACTION_LOCKED_BOOT_COMPLETED, enabled = false)
        assertTrue("Deaktivierte Medikamente dürfen keinen Alarm erhalten", count == 0)
    }

    @Test
    fun `unbekannte Action plant keinen Alarm`() {
        DeStorage(context).saveMedication(
            Medication(id = 2, name = "TestMed2", dosage = "", timeHour = 9, timeMinute = 0, isEnabled = true)
        )
        BootReceiver().onReceive(context, Intent("com.unbekannt.IRGENDWAS"))

        val count = shadowOf(context.getSystemService(AlarmManager::class.java))
            .scheduledAlarms.size
        assertTrue("Unbekannte Action darf keine Alarme anlegen", count == 0)
    }

    @Test
    fun `canScheduleExact gibt true zurueck auf API unter 31`() {
        assertTrue(AlarmScheduler.canScheduleExact(context))
    }
}
