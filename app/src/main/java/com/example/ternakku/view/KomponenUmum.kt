package com.example.ternakku.view

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ternakku.R
import com.example.ternakku.modeldata.hariIniUtcMillis
import com.example.ternakku.modeldata.millisKeTanggal
import com.example.ternakku.modeldata.tanggalKeMillis
import com.example.ternakku.ui.theme.CoklatMuda
import com.example.ternakku.ui.theme.CoklatTanah
import com.example.ternakku.ui.theme.CoklatTua
import com.example.ternakku.ui.theme.HijauMuda
import com.example.ternakku.ui.theme.HijauTeal
import com.example.ternakku.ui.theme.KremTerang
import com.example.ternakku.ui.theme.LatarTernak
import com.example.ternakku.ui.theme.MerahBata
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// ===================== LATAR GRADASI =====================
@Composable
fun LatarTernakBox(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LatarTernak),
        content = content
    )
}

// ===================== LOADING =====================
@Composable
fun OnLoading(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = CoklatTanah)
        Spacer(Modifier.height(12.dp))
        Text(text = stringResource(R.string.loading), color = CoklatTua)
    }
}

// ===================== ERROR + COBA LAGI =====================
@Composable
fun OnError(
    pesan: String,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = MerahBata,
            modifier = Modifier.size(64.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.gagal),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = CoklatTua
        )
        Text(
            text = pesan,
            textAlign = TextAlign.Center,
            color = CoklatTua,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        Button(onClick = retryAction) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.retry))
        }
    }
}

// ===================== PESAN KOSONG =====================
@Composable
fun PesanKosong(pesan: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = pesan,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
            color = CoklatTua
        )
    }
}

// ===================== DIALOG KONFIRMASI HAPUS =====================
@Composable
fun DialogKonfirmasiHapus(
    namaHewan: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Delete, contentDescription = null, tint = MerahBata) },
        title = { Text(stringResource(R.string.attention)) },
        text = {
            Text("${stringResource(R.string.tanya)}\n\n\"$namaHewan\" akan dihapus permanen.")
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(R.string.yes),
                    color = MerahBata,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.no))
            }
        }
    )
}

// ===================== AVATAR & CHIP STATUS =====================
@Composable
fun AvatarHewan(jenis: String, modifier: Modifier = Modifier, ukuran: Dp = 52.dp) {
    Box(
        modifier = modifier
            .size(ukuran)
            .clip(CircleShape)
            .background(HijauMuda),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = jenis.trim().take(1).uppercase(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = CoklatTua
        )
    }
}

@Composable
fun ChipStatus(status: String, modifier: Modifier = Modifier) {
    val tersedia = status == "tersedia"
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = if (tersedia) HijauTeal else CoklatMuda
    ) {
        Text(
            text = stringResource(if (tersedia) R.string.tersedia else R.string.terjual),
            color = KremTerang,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

// ===================== FIELD PASSWORD =====================
@Composable
fun FieldPassword(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    pesanError: String? = null,
    enabled: Boolean = true,
    imeAction: ImeAction = ImeAction.Done,
    onDone: () -> Unit = {}
) {
    var tampil by rememberSaveable { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
        trailingIcon = {
            TextButton(onClick = { tampil = !tampil }) {
                Text(if (tampil) "Sembunyi" else "Lihat")
            }
        },
        visualTransformation = if (tampil) VisualTransformation.None
        else PasswordVisualTransformation(),
        isError = pesanError != null,
        supportingText = if (pesanError != null) {
            { Text(pesanError) }
        } else null,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        singleLine = true,
        enabled = enabled,
        modifier = modifier
    )
}

// ===================== FIELD TANGGAL (DatePicker) =====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FieldTanggal(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    pesanError: String? = null,
    enabled: Boolean = true
) {
    var tampilPicker by remember { mutableStateOf(false) }

    // Field read-only: ketika diketuk, kalender langsung terbuka
    val interaksi = remember { MutableInteractionSource() }
    val ditekan by interaksi.collectIsPressedAsState()
    LaunchedEffect(ditekan) {
        if (ditekan && enabled) tampilPicker = true
    }

    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        enabled = enabled,
        label = { Text(stringResource(R.string.tanggal_lahir)) },
        placeholder = { Text("Ketuk untuk memilih") },
        isError = pesanError != null,
        supportingText = {
            Text(pesanError ?: "Opsional, tidak boleh setelah hari ini")
        },
        trailingIcon = {
            Row {
                if (value.isNotEmpty()) {
                    IconButton(onClick = { onValueChange("") }, enabled = enabled) {
                        Icon(Icons.Default.Clear, contentDescription = "Hapus tanggal")
                    }
                }
                IconButton(onClick = { tampilPicker = true }, enabled = enabled) {
                    Icon(Icons.Default.DateRange, contentDescription = "Pilih tanggal")
                }
            }
        },
        interactionSource = interaksi,
        singleLine = true,
        modifier = modifier
    )

    if (tampilPicker) {
        val batasHariIni = remember { hariIniUtcMillis() }
        val tahunIni = remember { Calendar.getInstance().get(Calendar.YEAR) }
        val stateTanggal = rememberDatePickerState(
            initialSelectedDateMillis = tanggalKeMillis(value)?.takeIf { it <= batasHariIni },
            yearRange = 1900..tahunIni,
            // Tanggal setelah hari ini tidak bisa dipilih
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= batasHariIni

                override fun isSelectableYear(year: Int): Boolean = year <= tahunIni
            }
        )
        DatePickerDialog(
            onDismissRequest = { tampilPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        stateTanggal.selectedDateMillis?.let { onValueChange(millisKeTanggal(it)) }
                        tampilPicker = false
                    },
                    enabled = stateTanggal.selectedDateMillis != null
                ) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { tampilPicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = stateTanggal)
        }
    }
}

// ===================== FORMAT TAMPILAN =====================
private val LOCALE_ID: Locale = Locale.forLanguageTag("id-ID")

// 15000000 -> "Rp 15.000.000"
fun formatRupiah(harga: Int): String =
    "Rp " + NumberFormat.getNumberInstance(LOCALE_ID).format(harga)

// "2024-03-15" -> "15 Maret 2024"
fun formatTanggalIndonesia(tanggal: String?): String {
    if (tanggal.isNullOrBlank()) return "-"
    val millis = tanggalKeMillis(tanggal) ?: return tanggal
    return SimpleDateFormat("d MMMM yyyy", LOCALE_ID).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(millis))
}

// Tombol utama dengan spinner saat loading (dipakai di Login, Register, Simpan)
@Composable
fun TombolUtama(
    teks: String,
    onClick: () -> Unit,
    enabled: Boolean,
    sedangLoading: Boolean,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = enabled && !sedangLoading,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CoklatTanah,
            contentColor = KremTerang
        ),
        modifier = modifier.height(50.dp)
    ) {
        if (sedangLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = KremTerang,
                strokeWidth = 2.dp
            )
        } else {
            Text(teks, fontWeight = FontWeight.Bold)
        }
    }
}