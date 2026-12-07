package com.example.ternakku.modeldata

// Daftar jenis hewan ternak yang bisa dipilih di form
val DAFTAR_JENIS_HEWAN = listOf(
    "Sapi", "Kerbau", "Kambing", "Domba", "Kuda", "Ayam", "Bebek", "Kelinci"
)

private val IKON_JENIS = mapOf(
    "Sapi" to "🐄",
    "Kerbau" to "🐃",
    "Kambing" to "🐐",
    "Domba" to "🐑",
    "Kuda" to "🐎",
    "Ayam" to "🐔",
    "Bebek" to "🦆",
    "Kelinci" to "🐇"
)

// Mengelompokkan jenis ke kategori di daftar.
// Data lama seperti "Sapi Limousin" tetap masuk kategori "Sapi".
fun kategoriJenis(jenis: String): String =
    DAFTAR_JENIS_HEWAN.firstOrNull { jenis.trim().startsWith(it, ignoreCase = true) }
        ?: jenis.trim()

// Ikon emoji untuk setiap jenis, 🐾 jika tidak dikenal
fun ikonJenis(jenis: String): String = IKON_JENIS[kategoriJenis(jenis)] ?: "🐾"