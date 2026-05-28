package com.example.medreminder.data

import android.content.Context

// Geräteverschlüsselter Speicher (DE) – vor Entsperrung lesbar
// Speichert: IDs, Alarmzeiten, Aktivierungsstatus (keine Namen)
class DeStorage(context: Context) {

    private val prefs = context.createDeviceProtectedStorageContext()
        .getSharedPreferences("de_medications", Context.MODE_PRIVATE)

    // Nächste freie ID vergeben und intern hochzählen
    fun nextId(): Int {
        val id = prefs.getInt("next_id", 1)
        prefs.edit().putInt("next_id", id + 1).apply()
        return id
    }

    // Zeitdaten und Status speichern; ID zur Liste hinzufügen falls neu
    fun saveMedication(medication: Medication) {
        val ids = getMedicationIds().toMutableList()
        if (medication.id !in ids) ids.add(medication.id)
        prefs.edit().apply {
            putString("ids", ids.joinToString(","))
            putInt("med_${medication.id}_hour", medication.timeHour)
            putInt("med_${medication.id}_minute", medication.timeMinute)
            putBoolean("med_${medication.id}_enabled", medication.isEnabled)
            apply()
        }
    }

    // Kommagetrennte ID-Liste parsen; fehlerhafte Einträge überspringen
    fun getMedicationIds(): List<Int> {
        val raw = prefs.getString("ids", "") ?: ""
        return if (raw.isBlank()) emptyList()
        else raw.split(",").mapNotNull { it.trim().toIntOrNull() }
    }

    // Gibt Triple(Stunde, Minute, Aktiviert) zurück, null wenn ID unbekannt
    fun getMedicationSchedule(id: Int): Triple<Int, Int, Boolean>? {
        if (id !in getMedicationIds()) return null
        return Triple(
            prefs.getInt("med_${id}_hour", 8),
            prefs.getInt("med_${id}_minute", 0),
            prefs.getBoolean("med_${id}_enabled", true)
        )
    }

    // Nur den Aktivierungsstatus ändern, Zeitdaten unberührt lassen
    fun setEnabled(id: Int, enabled: Boolean) {
        prefs.edit().putBoolean("med_${id}_enabled", enabled).apply()
    }

    // ID aus Liste entfernen und alle zugehörigen Keys löschen
    fun deleteMedication(id: Int) {
        val ids = getMedicationIds().toMutableList().also { it.remove(id) }
        prefs.edit().apply {
            putString("ids", ids.joinToString(","))
            remove("med_${id}_hour")
            remove("med_${id}_minute")
            remove("med_${id}_enabled")
            apply()
        }
    }
}
