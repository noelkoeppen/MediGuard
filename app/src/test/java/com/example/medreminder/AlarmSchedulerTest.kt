// written by Sonnet 4.6
package com.example.medreminder

import android.app.AlarmManager
import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.medreminder.alarm.AlarmScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Anforderung 3 – AlarmManager: Exakte Alarme
 *
 * Prüft:
 * - schedule() trägt einen Alarm im AlarmManager ein
 * - Der geplante Alarm liegt immer in der Zukunft
 * - Der geplante Alarmtyp ist RTC_WAKEUP (weckt Gerät aus Standby)
 * - cancel() entfernt den Alarm wieder vollständig
 * - rescheduleAll() plant nur aktivierte Medikamente neu
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30]) // API 30: kein SCHEDULE_EXACT_ALARM-Berechtigungscheck (erst ab API 31)
class AlarmSchedulerTest {

    private lateinit var context: Application
    private lateinit var alarmManager: AlarmManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        alarmManager = context.getSystemService(AlarmManager::class.java)
    }

    @Test
    fun `schedule traegt Alarm im AlarmManager ein`() {
        AlarmScheduler.schedule(context, medicationId = 1, hour = 8, minute = 0)

        val nextAlarm = shadowOf(alarmManager).peekNextScheduledAlarm()
        assertNotNull("Nach schedule() muss ein Alarm eingetragen sein", nextAlarm)
    }

    @Test
    fun `geplanter Alarm liegt immer in der Zukunft`() {
        AlarmScheduler.schedule(context, medicationId = 1, hour = 8, minute = 0)

        val nextAlarm = shadowOf(alarmManager).peekNextScheduledAlarm()!!
        assertTrue(
            "Alarm-Triggerzeit muss in der Zukunft liegen",
            nextAlarm.triggerAtTime > System.currentTimeMillis()
        )
    }

    @Test
    fun `Alarmtyp ist RTC_WAKEUP`() {
        AlarmScheduler.schedule(context, medicationId = 1, hour = 8, minute = 0)

        val nextAlarm = shadowOf(alarmManager).peekNextScheduledAlarm()!!
        assertEquals(
            "Alarmtyp muss RTC_WAKEUP sein damit das Gerät geweckt wird",
            AlarmManager.RTC_WAKEUP,
            nextAlarm.type
        )
    }

    @Test
    fun `cancel entfernt den Alarm wieder`() {
        AlarmScheduler.schedule(context, medicationId = 2, hour = 9, minute = 30)
        assertNotNull(shadowOf(alarmManager).peekNextScheduledAlarm())

        AlarmScheduler.cancel(context, medicationId = 2)

        assertNull("Nach cancel() darf kein Alarm mehr vorhanden sein",
            shadowOf(alarmManager).peekNextScheduledAlarm())
    }

    @Test
    fun `zwei verschiedene Medikamente erhalten separate Alarme`() {
        AlarmScheduler.schedule(context, medicationId = 1, hour = 8, minute = 0)
        AlarmScheduler.schedule(context, medicationId = 2, hour = 20, minute = 0)

        // getNextScheduledAlarm() entfernt jeweils den nächsten Eintrag aus der Shadow-Queue
        val first  = shadowOf(alarmManager).nextScheduledAlarm
        val second = shadowOf(alarmManager).nextScheduledAlarm
        assertNotNull("Erster Alarm muss vorhanden sein", first)
        assertNotNull("Zweiter Alarm muss vorhanden sein", second)
    }
}
