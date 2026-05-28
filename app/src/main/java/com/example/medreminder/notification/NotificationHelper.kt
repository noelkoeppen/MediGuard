package com.example.medreminder.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.medreminder.MainActivity
import com.example.medreminder.data.CeStorage

// Erstellt den Benachrichtigungskanal und zeigt Medikamenten-Erinnerungen
object NotificationHelper {

    private const val CHANNEL_ID   = "mediguard_reminders"
    private const val CHANNEL_NAME = "Medikamentenerinnerungen"

    // Kanal einmalig anlegen (idempotent, kann mehrfach aufgerufen werden)
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Tägliche Erinnerungen für Medikamente"
                enableVibration(true)
                enableLights(true)
            }
            notificationManager(context).createNotificationChannel(channel)
        }
    }

    // Benachrichtigung anzeigen
    // - gesperrt:    generische Notification (VISIBILITY_PUBLIC → voll sichtbar auf Sperrbildschirm)
    // - entsperrt:   detaillierte Notification (VISIBILITY_PRIVATE) +
    //                publicVersion = generischer Text, den Android auf dem Sperrbildschirm zeigt
    fun showMedicationNotification(context: Context, medicationId: Int, isUnlocked: Boolean) {
        val tapIntent = buildTapIntent(context, medicationId)

        if (!isUnlocked) {
            // Gerät gesperrt: CE nicht verfügbar → nur generischer Text
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle("Zeit für Ihre Medikamente!")
                .setContentText("Entsperren um Details zu sehen")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setContentIntent(tapIntent)
                .setAutoCancel(true)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .build()
            notificationManager(context).notify(medicationId, notification)
            return
        }

        // Gerät entsperrt: Name + Dosierung aus CE-Storage lesen
        val ce    = CeStorage(context)
        val label = buildLabel(ce.getName(medicationId), ce.getDosage(medicationId))

        // Sperrbildschirm-Version: kein Medikamentenname sichtbar
        val publicVersion = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("Zeit für Ihre Medikamente!")
            .setContentText("Entsperren um Details zu sehen")
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()

        // Vollständige Version: nur im entsperrten Zustand sichtbar
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("Zeit für Ihr Medikament")
            .setContentText("Bitte nehmen Sie: $label")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(tapIntent)
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(publicVersion)   // Sperrbildschirm zeigt publicVersion statt "Inhalt ausgeblendet"
            .build()

        notificationManager(context).notify(medicationId, notification)
    }

    // "Ibuprofen (400 mg)" oder nur Name wenn keine Dosierung
    private fun buildLabel(name: String, dosage: String): String =
        if (dosage.isNotBlank()) "$name ($dosage)" else name

    private fun buildTapIntent(context: Context, medicationId: Int): PendingIntent =
        PendingIntent.getActivity(
            context,
            medicationId,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("medication_id", medicationId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    private fun notificationManager(context: Context): NotificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
}
