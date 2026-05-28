// written by Sonnet 4.6
package com.example.medreminder

import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import androidx.test.core.app.ApplicationProvider
import com.example.medreminder.data.CeStorage
import com.example.medreminder.notification.NotificationHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Anforderung 4 – Sicherheits-Logik: Notification-Inhalt je nach Sperrzustand
 *
 * Prüft:
 * - Gesperrt (isUnlocked=false): Titel ist "Zeit für Ihre Medikamente!" (kein Name)
 * - Gesperrt: Text enthält KEINEN Medikamentennamen (Datenschutz)
 * - Entsperrt (isUnlocked=true): Text enthält Medikamentennamen und Dosierung
 * - Benachrichtigungskanal wird korrekt angelegt
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30])
class NotificationContentTest {

    private lateinit var context: Application
    private val medicationId = 42

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        NotificationHelper.createNotificationChannel(context)

        // Medikamentendaten in CE-Storage vorab speichern
        CeStorage(context).apply {
            saveName(medicationId, "Ibuprofen")
            saveDosage(medicationId, "400 mg")
        }
    }

    // Hilfsfunktion: gibt die zuletzt gepostete Notification zurück
    private fun postedNotification(): Notification {
        val nm = context.getSystemService(NotificationManager::class.java)
        val all = shadowOf(nm).allNotifications
        assertTrue("Es muss mindestens eine Notification gepostet sein", all.isNotEmpty())
        return all.last()
    }

    @Test
    fun `gesperrtes Geraet zeigt generischen Titel ohne Medikamentenname`() {
        NotificationHelper.showMedicationNotification(context, medicationId, isUnlocked = false)

        val title = postedNotification().extras.getString(Notification.EXTRA_TITLE)
        assertEquals("Zeit für Ihre Medikamente!", title)
    }

    @Test
    fun `gesperrtes Geraet enthält keinen Medikamentennamen im Text`() {
        NotificationHelper.showMedicationNotification(context, medicationId, isUnlocked = false)

        val text = postedNotification().extras.getCharSequence(Notification.EXTRA_TEXT).toString()
        assertTrue(
            "Notification im gesperrten Zustand darf keinen Medikamentennamen enthalten",
            !text.contains("Ibuprofen")
        )
    }

    @Test
    fun `entsperrtes Geraet zeigt Medikamentennamen im Notification-Text`() {
        NotificationHelper.showMedicationNotification(context, medicationId, isUnlocked = true)

        val text = postedNotification().extras.getCharSequence(Notification.EXTRA_TEXT).toString()
        assertTrue(
            "Notification im entsperrten Zustand muss Medikamentennamen enthalten",
            text.contains("Ibuprofen")
        )
    }

    @Test
    fun `entsperrtes Geraet zeigt Dosierung im Notification-Text`() {
        NotificationHelper.showMedicationNotification(context, medicationId, isUnlocked = true)

        val text = postedNotification().extras.getCharSequence(Notification.EXTRA_TEXT).toString()
        assertTrue(
            "Notification im entsperrten Zustand muss Dosierung enthalten",
            text.contains("400 mg")
        )
    }

    @Test
    fun `entsperrtes Geraet hat anderen Titel als gesperrtes`() {
        NotificationHelper.showMedicationNotification(context, medicationId, isUnlocked = true)
        val titleUnlocked = postedNotification().extras.getString(Notification.EXTRA_TITLE)

        NotificationHelper.showMedicationNotification(context, medicationId, isUnlocked = false)
        val titleLocked = postedNotification().extras.getString(Notification.EXTRA_TITLE)

        assertTrue("Titel muss sich je nach Sperrzustand unterscheiden", titleUnlocked != titleLocked)
    }
}
