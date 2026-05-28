package com.example.medreminder.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.medreminder.data.DeStorage
import java.util.Calendar

// Verwaltet AlarmManager-Einträge für alle Medikamente
object AlarmScheduler {

    const val ACTION_ALARM        = "com.example.medreminder.ALARM"
    const val EXTRA_MEDICATION_ID = "medication_id"

    // Exakten Alarm setzen; Fallback auf ungenauen Alarm falls Berechtigung fehlt
    fun schedule(context: Context, medicationId: Int, hour: Int, minute: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = buildPendingIntent(context, medicationId)
        val triggerAt = nextOccurrenceMillis(hour, minute)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            return
        }
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
    }

    // Laufenden Alarm abbrechen; tut nichts wenn kein Alarm existiert
    fun cancel(context: Context, medicationId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = PendingIntent.getBroadcast(
            context,
            medicationId,
            Intent(context, AlarmReceiver::class.java).setAction(ACTION_ALARM),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        alarmManager.cancel(pending)
        pending.cancel()
    }

    // Alle aktivierten Alarme neu eintragen (nach Reboot oder App-Start)
    fun rescheduleAll(context: Context) {
        val deStorage = DeStorage(context)
        deStorage.getMedicationIds().forEach { id ->
            val (hour, minute, enabled) = deStorage.getMedicationSchedule(id) ?: return@forEach
            if (enabled) schedule(context, id, hour, minute)
        }
    }

    // Gibt zurück ob exakte Alarme erlaubt sind
    fun canScheduleExact(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return am.canScheduleExactAlarms()
    }

    // Expliziter PendingIntent direkt auf AlarmReceiver; requestCode = medicationId für Eindeutigkeit
    private fun buildPendingIntent(context: Context, medicationId: Int): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            medicationId,
            Intent(context, AlarmReceiver::class.java)
                .setAction(ACTION_ALARM)
                .putExtra(EXTRA_MEDICATION_ID, medicationId),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    // Nächste Auslösezeit: heute wenn noch nicht vergangen, sonst morgen
    private fun nextOccurrenceMillis(hour: Int, minute: Int): Long =
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }.timeInMillis
}
