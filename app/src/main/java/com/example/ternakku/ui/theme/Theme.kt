package com.example.ternakku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SkemaWarnaTernak = lightColorScheme(
    primary = CoklatTanah,
    onPrimary = KremTerang,
    primaryContainer = KuningPasir,
    onPrimaryContainer = CoklatTua,
    secondary = HijauTeal,
    onSecondary = KremTerang,
    secondaryContainer = HijauMuda,
    onSecondaryContainer = CoklatTua,
    tertiary = OranyeAksen,
    onTertiary = KremTerang,
    background = KremTerang,
    onBackground = CoklatTua,
    surface = KuningKartu,
    onSurface = CoklatTua,
    surfaceVariant = KuningPasir,
    onSurfaceVariant = CoklatTanah,
    outline = CoklatMuda,
    error = MerahBata,
    onError = KremTerang
)

@Composable
fun TernakkuTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SkemaWarnaTernak,
        typography = Typography,
        content = content
    )
}