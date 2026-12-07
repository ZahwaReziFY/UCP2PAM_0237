package com.example.ternakku.modeldata

import android.util.Patterns
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// ===================== TANGGAL =====================
// Pakai SimpleDateFormat (bukan java.time) supaya aman untuk minSdk 24

private val ZONA_UTC: TimeZone = TimeZone.getTimeZone("UTC")
private val POLA_TANGGAL = Regex("""\d{4}-\d{2}-\d{2}""")

private fun formatTanggal(): SimpleDateFormat =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        isLenient = false
        timeZone = ZONA_UTC
    }

// Tanggal hari ini (menurut jam HP) dalam milidetik UTC, sama seperti format DatePicker
fun hariIniUtcMillis(): Long {
    val lokal = Calendar.getInstance()
    return Calendar.getInstance(ZONA_UTC).apply {
        clear()
        set(
            lokal.get(Calendar.YEAR),
            lokal.get(Calendar.MONTH),
            lokal.get(Calendar.DAY_OF_MONTH)
        )
    }.timeInMillis
}

fun millisKeTanggal(millis: Long): String = formatTanggal().format(Date(millis))

fun tanggalKeMillis(tanggal: String): Long? = try {
    formatTanggal().parse(tanggal)?.time
} catch (e: ParseException) {
    null
}

// ===================== HEWAN =====================
// Field kosong tidak dianggap error (supaya form baru tidak langsung merah),
// tapi tombol Simpan tetap nonaktif sampai field wajib terisi.
fun DetailHewan.validasi(): ErrorHewan {
    val n = nama.trim()
    val j = jenis.trim()
    val t = tanggalLahir.trim()
    val h = harga.trim()

    return ErrorHewan(
        nama = when {
            n.isEmpty() -> null
            n.length < 2 -> "Nama minimal 2 karakter"
            n.length > 50 -> "Nama maksimal 50 karakter"
            n.none { it.isLetter() } -> "Nama harus mengandung huruf, tidak boleh hanya angka"
            !n.all { it.isLetterOrDigit() || it == ' ' || it == '-' } ->
                "Nama hanya boleh huruf, angka, spasi, dan tanda -"
            else -> null
        },
        jenis = when {
            j.isEmpty() -> null
            j.length < 3 -> "Jenis minimal 3 karakter"
            !j.all { it.isLetter() || it == ' ' } -> "Jenis hanya boleh berisi huruf"
            else -> null
        },
        tanggalLahir = when {
            t.isEmpty() -> null
            !POLA_TANGGAL.matches(t) -> "Format tanggal harus YYYY-MM-DD"
            else -> {
                val millis = tanggalKeMillis(t)
                when {
                    millis == null -> "Tanggal tidak valid"
                    millis > hariIniUtcMillis() -> "Tanggal lahir tidak boleh setelah hari ini"
                    else -> null
                }
            }
        },
        harga = when {
            h.isEmpty() -> null
            h.any { !it.isDigit() } -> "Harga hanya boleh berisi angka"
            else -> {
                val angka = h.toLongOrNull()
                when {
                    angka == null || angka > Int.MAX_VALUE -> "Harga terlalu besar"
                    angka <= 0L -> "Harga harus lebih dari 0"
                    else -> null
                }
            }
        }
    )
}

// ===================== EMAIL =====================
private fun pesanErrorEmail(email: String): String? {
    val e = email.trim()
    return when {
        e.isEmpty() -> null
        !e.contains("@") -> "Email harus mengandung @"
        !Patterns.EMAIL_ADDRESS.matcher(e).matches() ->
            "Format email salah (contoh: nama@mail.com)"
        else -> null
    }
}

// ===================== LOGIN =====================
fun DetailLogin.toUIStateLogin(): UIStateLogin {
    val error = ErrorLogin(
        email = pesanErrorEmail(email)
    )
    return UIStateLogin(
        detailLogin = this,
        errorLogin = error,
        isEntryValid = email.isNotBlank() && password.isNotBlank() && error.email == null
    )
}

// ===================== REGISTER =====================
// Aturan sama dengan validasi di backend (auth.validation.js)
fun DetailRegister.toUIStateRegister(): UIStateRegister {
    val u = username.trim()
    val error = ErrorRegister(
        username = when {
            u.isEmpty() -> null
            u.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
            u.length < 3 -> "Username minimal 3 karakter"
            else -> null
        },
        email = pesanErrorEmail(email),
        password = if (password.isNotEmpty() && password.length < 8)
            "Password minimal 8 karakter" else null,
        konfirmasiPassword = if (konfirmasiPassword.isNotEmpty() && konfirmasiPassword != password)
            "Konfirmasi password tidak sama" else null
    )
    return UIStateRegister(
        detailRegister = this,
        errorRegister = error,
        isEntryValid = u.isNotEmpty() && email.isNotBlank() && password.isNotEmpty() &&
                konfirmasiPassword.isNotEmpty() && !error.adaError
    )
}