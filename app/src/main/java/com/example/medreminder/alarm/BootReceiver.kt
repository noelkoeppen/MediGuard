package com.example.medreminder.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

// Stellt alle Alarme nach einem Neustart wieder her (AlarmManager verliert sie beim Reboot)
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_LOCKED_BOOT_COMPLETED,
            Intent.ACTION_BOOT_COMPLETED -> AlarmScheduler.rescheduleAll(context)
        }
    }
}
