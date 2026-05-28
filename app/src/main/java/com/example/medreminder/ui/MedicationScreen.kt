package com.example.medreminder.ui

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.medreminder.data.HistoryAction
import com.example.medreminder.data.HistoryEntry
import com.example.medreminder.data.Medication
import kotlinx.coroutines.launch

// Hauptscreen: Tab-Navigation zwischen Medikamenten-Liste und Verlauf
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationScreen(vm: MedicationViewModel = viewModel()) {
    val medications     by vm.medications.collectAsState()
    val history         by vm.history.collectAsState()
    val canScheduleExact by vm.canScheduleExact.collectAsState()

    var selectedTab     by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope           = rememberCoroutineScope()
    val context         = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MediGuard", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(Modifier.padding(padding)) {

            // Banner einblenden wenn exakte Alarme nicht erlaubt sind
            if (!canScheduleExact) {
                ExactAlarmBanner {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        context.startActivity(
                            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                }
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                    Text("Medikamente", Modifier.padding(vertical = 12.dp))
                }
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                    Text("Verlauf (${history.size})", Modifier.padding(vertical = 12.dp))
                }
            }

            when (selectedTab) {
                0 -> MedicationTab(
                    medications = medications,
                    onAdd = { name, dosage, hour, minute ->
                        vm.addMedication(name, dosage, hour, minute)
                        scope.launch { snackbarHostState.showSnackbar("$name hinzugefügt") }
                    },
                    onToggle = { id, enabled -> vm.setEnabled(id, enabled) },
                    onDelete = { id -> vm.deleteMedication(id) },
                    onLog = { id, action ->
                        vm.logAction(id, action)
                        scope.launch { snackbarHostState.showSnackbar(action.label + " protokolliert") }
                    }
                )
                1 -> HistoryTab(
                    history = history,
                    onClear = {
                        vm.clearHistory()
                        scope.launch { snackbarHostState.showSnackbar("Verlauf gelöscht") }
                    }
                )
            }
        }
    }
}

// ─── Exact-Alarm Banner ────────────────────────────────────────────────────

// Hinweis-Banner wenn SCHEDULE_EXACT_ALARM fehlt; Klick öffnet System-Einstellungen
@Composable
private fun ExactAlarmBanner(onOpenSettings: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Genaue Alarme nicht erlaubt. Erinnerungen können verspätet sein.",
                Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.width(8.dp))
            FilledTonalButton(onClick = onOpenSettings) { Text("Erlauben") }
        }
    }
}

// ─── Tab: Medikamente ─────────────────────────────────────────────────────

// Scrollbare Liste mit Eingabeformular oben und einer Karte pro Medikament
@Composable
private fun MedicationTab(
    medications: List<Medication>,
    onAdd: (name: String, dosage: String, hour: Int, minute: Int) -> Unit,
    onToggle: (id: Int, enabled: Boolean) -> Unit,
    onDelete: (id: Int) -> Unit,
    onLog: (id: Int, action: HistoryAction) -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { AddMedicationCard(onAdd) }
        item { HorizontalDivider() }
        if (medications.isEmpty()) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Noch keine Medikamente eingetragen.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        items(medications, key = { it.id }) { med ->
            MedicationCard(med, onToggle, onDelete, onLog)
        }
    }
}

// Eingabeformular für ein neues Medikament
// - Uhrzeitfeld öffnet via transparenter Overlay-Box einen TimePicker-Dialog
// - Name ist Pflichtfeld; bei leerem Eintrag wird Fehler angezeigt
@Composable
private fun AddMedicationCard(onAdd: (name: String, dosage: String, hour: Int, minute: Int) -> Unit) {
    var name          by remember { mutableStateOf("") }
    var dosage        by remember { mutableStateOf("") }
    var hour          by remember { mutableIntStateOf(8) }
    var minute        by remember { mutableIntStateOf(0) }
    var nameError     by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Neues Medikament", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; nameError = false },
                label = { Text("Name") },
                isError = nameError,
                supportingText = { if (nameError) Text("Name darf nicht leer sein") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = dosage,
                onValueChange = { dosage = it },
                label = { Text("Dosierung (z. B. 400 mg)") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None),
                modifier = Modifier.fillMaxWidth()
            )

            // Transparente Box über dem read-only Textfeld verhindert Tastatur und öffnet Dialog
            Box(Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = "%02d:%02d".format(hour, minute),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Uhrzeit") },
                    modifier = Modifier.fillMaxWidth()
                )
                Box(Modifier.matchParentSize().clickable { showTimePicker = true })
            }

            Button(
                onClick = {
                    if (name.isBlank()) { nameError = true; return@Button }
                    onAdd(name, dosage, hour, minute)
                    name = ""; dosage = ""; hour = 8; minute = 0
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null, Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Hinzufügen")
            }
        }
    }

    if (showTimePicker) {
        MediGuardTimePickerDialog(
            initialHour = hour,
            initialMinute = minute,
            onConfirm = { h, m -> hour = h; minute = m; showTimePicker = false },
            onDismiss = { showTimePicker = false }
        )
    }
}

// Zeitauswahl-Dialog im 24-Stunden-Format
// - Umschaltbar zwischen Ziffernblatt und Tastatureingabe
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MediGuardTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )
    var clockMode by remember { mutableStateOf(true) }

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Uhrzeit wählen",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp)
                )

                if (clockMode) TimePicker(state = state) else TimeInput(state = state)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { clockMode = !clockMode }) {
                        Text(if (clockMode) "Tastatur" else "Ziffernblatt")
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text("Abbrechen") }
                    Spacer(Modifier.width(4.dp))
                    TextButton(onClick = { onConfirm(state.hour, state.minute) }) { Text("OK") }
                }
            }
        }
    }
}

// Karte für ein Medikament: Name, Dosierung, Uhrzeit, Alarm-Switch, Löschen, Aktions-Buttons
@Composable
private fun MedicationCard(
    med: Medication,
    onToggle: (Int, Boolean) -> Unit,
    onDelete: (Int) -> Unit,
    onLog: (Int, HistoryAction) -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        med.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (med.dosage.isNotBlank()) {
                        Text(
                            med.dosage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        med.formattedTime() + " Uhr",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = med.isEnabled, onCheckedChange = { onToggle(med.id, it) })
                Spacer(Modifier.width(4.dp))
                IconButton(onClick = { showDeleteDialog = true }) {
                    Icon(Icons.Default.Delete, "Löschen", tint = MaterialTheme.colorScheme.error)
                }
            }

            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HistoryAction.entries.forEach { action ->
                    FilledTonalButton(
                        onClick = { onLog(med.id, action) },
                        modifier = Modifier.weight(1f)
                    ) { Text(action.label, style = MaterialTheme.typography.labelSmall) }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Löschen?") },
            text = { Text("\"${med.name}\" und alle Alarme entfernen?") },
            confirmButton = {
                TextButton(onClick = { onDelete(med.id); showDeleteDialog = false }) {
                    Text("Löschen")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Abbrechen") }
            }
        )
    }
}

// ─── Tab: Verlauf ─────────────────────────────────────────────────────────

// Liste aller protokollierten Einnahmen mit optionalem Löschen-Button
@Composable
private fun HistoryTab(history: List<HistoryEntry>, onClear: () -> Unit) {
    var showClearDialog by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        if (history.isNotEmpty()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { showClearDialog = true }) { Text("Verlauf löschen") }
            }
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (history.isEmpty()) {
                item {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Noch keine Einträge.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            items(history, key = { "${it.timestamp}_${it.medicationId}" }) { entry ->
                HistoryEntryRow(entry)
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Verlauf löschen?") },
            text = { Text("Alle Einträge werden unwiderruflich entfernt.") },
            confirmButton = {
                TextButton(onClick = { onClear(); showClearDialog = false }) { Text("Löschen") }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Abbrechen") }
            }
        )
    }
}

// Eine Zeile im Verlauf: Name links, Aktionslabel rechts, Farbe je nach Aktion
@Composable
private fun HistoryEntryRow(entry: HistoryEntry) {
    val actionColor = when (entry.action) {
        HistoryAction.TAKEN   -> MaterialTheme.colorScheme.primary
        HistoryAction.SKIPPED -> MaterialTheme.colorScheme.secondary
        HistoryAction.MISSED  -> MaterialTheme.colorScheme.error
    }
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
        )
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    entry.displayLabel(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    entry.formattedDate(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                entry.action.label,
                style = MaterialTheme.typography.labelMedium,
                color = actionColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
