package com.example.medreminder.data

import android.content.Context

// Benutzerverschlüsselter Speicher (CE) – erst nach Entsperrung lesbar
// Speichert: Medikamentennamen und Dosierungen
class CeStorage(context: Context) {

    // applicationContext verwenden: ist immer CE, auch wenn ein DE-Context übergeben wird
    private val prefs = context.applicationContext
        .getSharedPreferences("ce_medications", Context.MODE_PRIVATE)

    fun saveName(id: Int, name: String) {
        prefs.edit().putString("med_${id}_name", name).apply()
    }

    // Fallback "Unbekannt" wenn kein Name gespeichert
    fun getName(id: Int): String =
        prefs.getString("med_${id}_name", null) ?: "Unbekannt"

    fun saveDosage(id: Int, dosage: String) {
        prefs.edit().putString("med_${id}_dosage", dosage).apply()
    }

    // Leerer String als Fallback (Dosierung ist optional)
    fun getDosage(id: Int): String =
        prefs.getString("med_${id}_dosage", "") ?: ""

    fun deleteMedication(id: Int) {
        prefs.edit()
            .remove("med_${id}_name")
            .remove("med_${id}_dosage")
            .apply()
    }
}
