package com.example.medreminder.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// HistoryEntry – Einzelner Eintrag im Einnahme-Verlaufsprotokoll
// - timestamp: Unix-Zeitstempel in Millisekunden
// - medicationId: Verweis auf das zugehörige Medikament
// - medicationName/Dosage: Snapshot zum Zeitpunkt der Aktion (bleibt erhalten nach Löschen)
// - action: Art der Aktion (Genommen / Übersprungen / Vergessen)
data class HistoryEntry(
    val timestamp: Long,
    val medicationId: Int,
    val medicationName: String,
    val medicationDosage: String = "",
    val action: HistoryAction
) {
    // formattedDate – Gibt Datum und Uhrzeit im deutschen Format zurück
    // - Format: "dd.MM.yyyy HH:mm" mit deutscher Locale
    fun formattedDate(): String =
        SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.GERMANY).format(Date(timestamp))

    // displayLabel – Lesbare Bezeichnung des Medikaments für die Verlaufsanzeige
    // - Mit Dosierung: "Ibuprofen (400 mg)"
    // - Ohne Dosierung: nur der Name
    fun displayLabel(): String =
        if (medicationDosage.isNotBlank()) "$medicationName ($medicationDosage)"
        else medicationName
}

// HistoryAction – Mögliche Aktionen die protokolliert werden können
// - TAKEN:   Medikament wurde eingenommen
// - SKIPPED: Einnahme bewusst übersprungen
// - MISSED:  Einnahme vergessen / verpasst
enum class HistoryAction(val label: String) {
    TAKEN("Genommen"),
    SKIPPED("Übersprungen"),
    MISSED("Vergessen")
}
