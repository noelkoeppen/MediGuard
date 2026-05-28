package com.example.medreminder.data

import android.content.Context
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject

// HistoryStorage – CE-Speicher für das Einnahme-Verlaufsprotokoll
// - Enthält Medikamentennamen → muss verschlüsselt gespeichert werden
// - Einträge als JSON-Array, neueste zuerst
// - Maximale Größe: 200 Einträge (älteste werden automatisch entfernt)
class HistoryStorage(context: Context) {

    private val prefs = context.getSharedPreferences("ce_history", Context.MODE_PRIVATE)

    // addEntry – Fügt einen neuen Verlaufseintrag hinzu
    // - Liest bestehende Einträge, fügt neuen am Anfang ein (Index 0)
    // - Begrenzt Liste auf 200 Einträge durch Entfernen des letzten Elements
    // - Serialisiert alle Einträge als JSON und speichert als String
    // - Fehler werden geloggt, ohne die App zum Absturz zu bringen
    fun addEntry(entry: HistoryEntry) {
        try {
            val entries = getEntries().toMutableList()
            entries.add(0, entry)
            if (entries.size > 200) entries.removeAt(entries.lastIndex)
            val array = JSONArray()
            entries.forEach { e ->
                array.put(JSONObject().apply {
                    put("ts",     e.timestamp)
                    put("id",     e.medicationId)
                    put("name",   e.medicationName)
                    put("dosage", e.medicationDosage)
                    put("action", e.action.name)
                })
            }
            prefs.edit().putString("log", array.toString()).apply()
        } catch (e: Exception) {
            Log.e("HistoryStorage", "addEntry fehlgeschlagen", e)
        }
    }

    // getEntries – Liest und deserialisiert alle Verlaufseinträge
    // - Parst JSON-Array aus SharedPreferences
    // - Korrupte Einzeleinträge werden übersprungen (mapNotNull + innerer try/catch)
    // - Bei vollständigem Parse-Fehler wird leere Liste zurückgegeben
    fun getEntries(): List<HistoryEntry> {
        val raw = prefs.getString("log", "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                try {
                    arr.getJSONObject(i).run {
                        HistoryEntry(
                            timestamp        = getLong("ts"),
                            medicationId     = getInt("id"),
                            medicationName   = getString("name"),
                            medicationDosage = optString("dosage", ""),
                            action           = HistoryAction.valueOf(getString("action"))
                        )
                    }
                } catch (e: Exception) {
                    Log.w("HistoryStorage", "Korrupter Eintrag bei Index $i wird übersprungen", e)
                    null
                }
            }
        } catch (e: Exception) {
            Log.e("HistoryStorage", "getEntries fehlgeschlagen", e)
            emptyList()
        }
    }

    // clearAll – Löscht den gesamten Verlauf
    // - Entfernt den "log"-Key aus SharedPreferences
    fun clearAll() {
        prefs.edit().remove("log").apply()
    }
}
