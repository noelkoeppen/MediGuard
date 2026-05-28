package com.example.medreminder

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.medreminder.alarm.AlarmScheduler
import com.example.medreminder.notification.NotificationHelper
import com.example.medreminder.ui.MedicationScreen
import com.example.medreminder.ui.theme.MedReminderTheme

// Einstiegspunkt der App
class MainActivity : ComponentActivity() {

    // Ergebnis der Benachrichtigungs-Berechtigung wird passiv verarbeitet
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.createNotificationChannel(this)
        requestNotificationPermissionIfNeeded()
        requestBatteryOptimizationExemptionIfNeeded()
        // Fallback: Alarme neu eintragen falls BootReceiver durch Akkuoptimierung blockiert wurde
        AlarmScheduler.rescheduleAll(this)
        enableEdgeToEdge()
        setContent {
            MedReminderTheme {
                MedicationScreen()
            }
        }
    }

    // Benachrichtigungs-Berechtigung anfragen falls noch nicht erteilt
    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // System-Dialog öffnen damit Akkuoptimierung die Alarme nicht blockiert
    private fun requestBatteryOptimizationExemptionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = getSystemService(POWER_SERVICE) as PowerManager
            if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                startActivity(
                    Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                        data = Uri.parse("package:$packageName")
                    }
                )
            }
        }
    }
}
