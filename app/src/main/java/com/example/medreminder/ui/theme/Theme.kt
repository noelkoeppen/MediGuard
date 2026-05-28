package com.example.medreminder.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── Hell-Schema: Weiß-Grün ─────────────────────────────────────────────────
// - Hintergrund und Oberflächen nahezu weiß (NeutralGrey99)
// - Primärfarben in kräftigem Grün (Green40)
// - Behälterfarben in zartem Mintgrün (Green95)
private val LightColorScheme = lightColorScheme(
    primary              = Green40,
    onPrimary            = Color.White,
    primaryContainer     = Green95,
    onPrimaryContainer   = Green10,
    secondary            = LightGreen40,
    onSecondary          = Color.White,
    secondaryContainer   = LightGreen90,
    onSecondaryContainer = LightGreen30,
    tertiary             = Teal40,
    onTertiary           = Color.White,
    tertiaryContainer    = Teal90,
    onTertiaryContainer  = Teal40,
    background           = NeutralGrey99,
    onBackground         = NeutralGrey10,
    surface              = NeutralGrey99,
    onSurface            = NeutralGrey10,
    surfaceVariant       = Green95,
    onSurfaceVariant     = Green20,
    error                = Red40,
    onError              = Color.White,
    errorContainer       = Red90,
    onErrorContainer     = Red40,
)

// ── Dunkel-Schema: Dunkelgrün ──────────────────────────────────────────────
// - Dunkle Hintergründe (NeutralGrey10)
// - Primärfarben in hellem Grün (Green80) für ausreichend Kontrast
private val DarkColorScheme = darkColorScheme(
    primary              = Green80,
    onPrimary            = Green20,
    primaryContainer     = Green30,
    onPrimaryContainer   = Green90,
    secondary            = LightGreen80,
    onSecondary          = LightGreen30,
    secondaryContainer   = LightGreen40,
    onSecondaryContainer = LightGreen90,
    tertiary             = Teal80,
    onTertiary           = Teal40,
    tertiaryContainer    = Teal40,
    onTertiaryContainer  = Teal90,
    background           = NeutralGrey10,
    onBackground         = NeutralGrey90,
    surface              = NeutralGrey10,
    onSurface            = NeutralGrey90,
    surfaceVariant       = NeutralGrey20,
    onSurfaceVariant     = Green80,
    error                = Red80,
    onError              = Red40,
    errorContainer       = Red40,
    onErrorContainer     = Red90,
)

// MedReminderTheme – zentrales Theme der App
// - Wählt Hell- oder Dunkel-Schema je nach Systemeinstellung
// - Dynamische Farben deaktiviert → eigenes Weiß-Grün-Design immer aktiv
@Composable
fun MedReminderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography,
        content     = content
    )
}
