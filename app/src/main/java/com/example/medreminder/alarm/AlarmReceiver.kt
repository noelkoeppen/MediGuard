package com.example.medreminder.alarm

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.UserManager
import com.example.medreminder.data.DeStorage
import com.example.medreminder.notification.NotificationHelper

// Empfängt Alarm-Broadcasts und zeigt die Benachrichtigung
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != AlarmScheduler.ACTION_ALARM) return

        val medicationId = intent.getIntExtra(AlarmScheduler.EXTRA_MEDICATION_ID, -1)
        if (medicationId == -1) return

        // Kanal hier erstellen, da MainActivity bei Hintergrundalarmen nicht offen ist
        NotificationHelper.createNotificationChannel(context)
        // Nur detaillierte Notification wenn CE verfügbar UND Bildschirm gerade entsperrt ist
        val showDetails = isUserUnlocked(context) && !isScreenLocked(context)
        NotificationHelper.showMedicationNotification(context, medicationId, showDetails)

        // Alarm für denselben Zeitpunkt am nächsten Tag neu eintragen
        val schedule = DeStorage(context).getMedicationSchedule(medicationId) ?: return
        val (hour, minute, enabled) = schedule
        if (enabled) AlarmScheduler.schedule(context, medicationId, hour, minute)
    }

    // true wenn CE-Storage verfügbar (Gerät seit Reboot mind. einmal entsperrt)
    private fun isUserUnlocked(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return true
        val um = context.getSystemService(Context.USER_SERVICE) as UserManager
        return um.isUserUnlocked
    }

    // true wenn Bildschirm gerade gesperrt ist (Keyguard aktiv)
    private fun isScreenLocked(context: Context): Boolean {
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        return km.isKeyguardLocked
    }
}
