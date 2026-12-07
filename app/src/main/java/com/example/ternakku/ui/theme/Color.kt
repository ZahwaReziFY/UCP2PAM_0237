package com.example.ternakku.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val HijauTeal = Color(0xFF2F7F72)
val HijauMuda = Color(0xFF8FC6A9)
val KuningPasir = Color(0xFFF3D77B)
val KuningKartu = Color(0xFFFBEBB0)
val KremTerang = Color(0xFFFFF8E1)
val CoklatTanah = Color(0xFF6B4A2B)
val CoklatTua = Color(0xFF3E2A16)
val CoklatMuda = Color(0xFFA9845A)
val OranyeAksen = Color(0xFFE8892B)
val MerahBata = Color(0xFFB3412E)

// Latar belakang layar: hijau di atas, kuning pasir di bawah
val LatarTernak = Brush.verticalGradient(
    colors = listOf(HijauTeal, HijauMuda, KuningPasir)
)