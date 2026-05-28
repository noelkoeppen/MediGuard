package com.example.medreminder.data

// Medication – Datenmodell für ein einzelnes Medikament
// - id: eindeutiger Schlüssel (aus DeStorage.nextId())
// - name/dosage: aus CE-Storage (benutzerverschlüsselt)
// - timeHour/timeMinute: Alarmzeit aus DE-Storage (geräteverschlüsselt)
// - isEnabled: steuert ob der tägliche Alarm aktiv ist
data class Medication(
    val id: Int,
    val name: String,       // CE-Storage – Medikamentenname
    val dosage: String,     // CE-Storage – z. B. "400 mg"
    val timeHour: Int,      // DE-Storage – Stunde der Alarmzeit
    val timeMinute: Int,    // DE-Storage – Minute der Alarmzeit
    val isEnabled: Boolean = true
) {
    // formattedTime – Gibt die Uhrzeit im Format "HH:MM" zurück
    // - Führende Null bei einstelligen Stunden/Minuten (z. B. "08:05")
    fun formattedTime(): String = "%02d:%02d".format(timeHour, timeMinute)

    // displayLabel – Lesbare Bezeichnung für UI und Benachrichtigungen
    // - Mit Dosierung: "Ibuprofen (400 mg)"
    // - Ohne Dosierung: nur der Name
    fun displayLabel(): String =
        if (dosage.isNotBlank()) "$name ($dosage)" else name
}
