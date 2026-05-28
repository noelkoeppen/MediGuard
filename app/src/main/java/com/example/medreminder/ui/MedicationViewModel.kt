package com.example.medreminder.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.medreminder.alarm.AlarmScheduler
import com.example.medreminder.data.CeStorage
import com.example.medreminder.data.DeStorage
import com.example.medreminder.data.HistoryAction
import com.example.medreminder.data.HistoryEntry
import com.example.medreminder.data.HistoryStorage
import com.example.medreminder.data.Medication
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Verbindet UI mit Storage und AlarmScheduler
class MedicationViewModel(app: Application) : AndroidViewModel(app) {

    private val deStorage      = DeStorage(app)
    private val ceStorage      = CeStorage(app)
    private val historyStorage = HistoryStorage(app)

    private val _medications      = MutableStateFlow<List<Medication>>(emptyList())
    val medications: StateFlow<List<Medication>> = _medications.asStateFlow()

    private val _history          = MutableStateFlow<List<HistoryEntry>>(emptyList())
    val history: StateFlow<List<HistoryEntry>> = _history.asStateFlow()

    private val _canScheduleExact = MutableStateFlow(true)
    val canScheduleExact: StateFlow<Boolean> = _canScheduleExact.asStateFlow()

    init {
        refresh()
    }

    // Daten aus Storage neu laden und Alarm-Berechtigung prüfen
    fun refresh() {
        _canScheduleExact.value = AlarmScheduler.canScheduleExact(getApplication())
        _medications.value = deStorage.getMedicationIds().mapNotNull { id ->
            val (hour, minute, enabled) = deStorage.getMedicationSchedule(id)
                ?: return@mapNotNull null
            Medication(
                id         = id,
                name       = ceStorage.getName(id),
                dosage     = ceStorage.getDosage(id),
                timeHour   = hour,
                timeMinute = minute,
                isEnabled  = enabled
            )
        }
        _history.value = historyStorage.getEntries()
    }

    // Medikament in DE + CE speichern und Alarm eintragen
    fun addMedication(name: String, dosage: String, hour: Int, minute: Int) {
        if (name.isBlank()) return
        val id  = deStorage.nextId()
        val med = Medication(
            id         = id,
            name       = name.trim(),
            dosage     = dosage.trim(),
            timeHour   = hour,
            timeMinute = minute,
            isEnabled  = true
        )
        deStorage.saveMedication(med)
        ceStorage.saveName(id, name.trim())
        ceStorage.saveDosage(id, dosage.trim())
        AlarmScheduler.schedule(getApplication(), id, hour, minute)
        refresh()
    }

    // Alarm abbrechen und Daten aus beiden Speichern entfernen
    fun deleteMedication(id: Int) {
        AlarmScheduler.cancel(getApplication(), id)
        deStorage.deleteMedication(id)
        ceStorage.deleteMedication(id)
        refresh()
    }

    // Alarm aktivieren oder deaktivieren
    fun setEnabled(id: Int, enabled: Boolean) {
        deStorage.setEnabled(id, enabled)
        if (enabled) {
            val (hour, minute, _) = deStorage.getMedicationSchedule(id) ?: return
            AlarmScheduler.schedule(getApplication(), id, hour, minute)
        } else {
            AlarmScheduler.cancel(getApplication(), id)
        }
        refresh()
    }

    // Einnahme-Aktion mit aktuellem Zeitstempel ins Logbuch schreiben
    fun logAction(medicationId: Int, action: HistoryAction) {
        historyStorage.addEntry(
            HistoryEntry(
                timestamp        = System.currentTimeMillis(),
                medicationId     = medicationId,
                medicationName   = ceStorage.getName(medicationId),
                medicationDosage = ceStorage.getDosage(medicationId),
                action           = action
            )
        )
        refresh()
    }

    fun clearHistory() {
        historyStorage.clearAll()
        refresh()
    }
}
