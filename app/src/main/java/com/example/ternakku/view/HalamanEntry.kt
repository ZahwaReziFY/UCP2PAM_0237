package com.example.ternakku.view

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DAFTAR_JENIS_HEWAN
import com.example.ternakku.modeldata.DetailHewan
import com.example.ternakku.modeldata.ErrorHewan
import com.example.ternakku.modeldata.UIStateHewan
import com.example.ternakku.modeldata.ikonJenis
import com.example.ternakku.ui.theme.CoklatTanah
import com.example.ternakku.ui.theme.CoklatTua
import com.example.ternakku.ui.theme.KremTerang
import com.example.ternakku.ui.theme.KuningKartu
import com.example.ternakku.ui.theme.MerahBata
import com.example.ternakku.uicontroller.route.DestinasiEntry
import com.example.ternakku.viewmodel.EntryViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.StatusSimpan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryHewanScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val statusSimpan = viewModel.statusSimpan

    LaunchedEffect(statusSimpan) {
        if (statusSimpan is StatusSimpan.Sukses) {
            Toast.makeText(context, statusSimpan.pesan, Toast.LENGTH_SHORT).show()
            viewModel.resetStatus()
            navigateBack()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiEntry.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        LatarTernakBox(modifier = Modifier.padding(innerPadding)) {
            EntryHewanBody(
                uiStateHewan = viewModel.uiStateHewan,
                statusSimpan = statusSimpan,
                onHewanValueChange = viewModel::updateUiState,
                onSaveClick = viewModel::simpanHewan,
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
            )
        }
    }
}

// Dipakai juga oleh HalamanEdit
@Composable
fun EntryHewanBody(
    uiStateHewan: UIStateHewan,
    statusSimpan: StatusSimpan,
    onHewanValueChange: (DetailHewan) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sedangMenyimpan = statusSimpan is StatusSimpan.Loading

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = KuningKartu),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            FormHewan(
                detailHewan = uiStateHewan.detailHewan,
                errorHewan = uiStateHewan.errorHewan,
                onValueChange = onHewanValueChange,
                enabled = !sedangMenyimpan,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )
        }

        if (statusSimpan is StatusSimpan.Error) {
            Surface(
                color = KremTerang,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = statusSimpan.pesan,
                    color = MerahBata,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        TombolUtama(
            teks = stringResource(R.string.btn_submit),
            onClick = onSaveClick,
            enabled = uiStateHewan.isEntryValid,
            sedangLoading = sedangMenyimpan,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun FormHewan(
    detailHewan: DetailHewan,
    errorHewan: ErrorHewan,
    modifier: Modifier = Modifier,
    onValueChange: (DetailHewan) -> Unit = {},
    enabled: Boolean = true
) {
    val errorNama = errorHewan.nama
    val errorHarga = errorHewan.harga
    val hargaAngka = detailHewan.harga.toIntOrNull()

    val keteranganHarga: (@Composable () -> Unit)? = when {
        errorHarga != null -> { { Text(errorHarga) } }
        hargaAngka != null -> { { Text(formatRupiah(hargaAngka)) } }
        else -> null
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = detailHewan.nama,
            onValueChange = { onValueChange(detailHewan.copy(nama = it)) },
            label = { Text(stringResource(R.string.nama)) },
            placeholder = { Text("Contoh: Limousin 01") },
            isError = errorNama != null,
            supportingText = if (errorNama != null) {
                { Text(errorNama) }
            } else null,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            ),
            singleLine = true,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )

        PilihJenisHewan(
            jenis = detailHewan.jenis,
            onPilih = { onValueChange(detailHewan.copy(jenis = it)) },
            pesanError = errorHewan.jenis,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )

        FieldTanggal(
            value = detailHewan.tanggalLahir,
            onValueChange = { onValueChange(detailHewan.copy(tanggalLahir = it)) },
            pesanError = errorHewan.tanggalLahir,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detailHewan.harga,
            // Hanya angka yang diterima, maksimal 10 digit
            onValueChange = { input ->
                onValueChange(detailHewan.copy(harga = input.filter { it.isDigit() }.take(10)))
            },
            label = { Text(stringResource(R.string.harga)) },
            prefix = { Text("Rp ") },
            isError = errorHarga != null,
            supportingText = keteranganHarga,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            singleLine = true,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = stringResource(R.string.status),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = CoklatTua
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            PilihanStatus(
                label = stringResource(R.string.tersedia),
                dipilih = detailHewan.status == "tersedia",
                onPilih = { onValueChange(detailHewan.copy(status = "tersedia")) },
                enabled = enabled
            )
            PilihanStatus(
                label = stringResource(R.string.terjual),
                dipilih = detailHewan.status == "terjual",
                onPilih = { onValueChange(detailHewan.copy(status = "terjual")) },
                enabled = enabled
            )
        }

        if (enabled) {
            Text(
                text = stringResource(R.string.required_field),
                style = MaterialTheme.typography.bodySmall,
                color = CoklatTanah
            )
        }
    }
}

// Dropdown jenis hewan: field diketuk -> daftar hewan ternak muncul
@Composable
fun PilihJenisHewan(
    jenis: String,
    onPilih: (String) -> Unit,
    modifier: Modifier = Modifier,
    pesanError: String? = null,
    enabled: Boolean = true
) {
    var terbuka by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = if (jenis.isBlank()) "" else "${ikonJenis(jenis)}  $jenis",
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(stringResource(R.string.jenis)) },
            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
            isError = pesanError != null,
            supportingText = if (pesanError != null) {
                { Text(pesanError) }
            } else null,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        // Lapisan transparen di atas field supaya ketukan membuka daftar
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(enabled = enabled) { terbuka = true }
        )
        DropdownMenu(
            expanded = terbuka,
            onDismissRequest = { terbuka = false }
        ) {
            DAFTAR_JENIS_HEWAN.forEach { pilihan ->
                DropdownMenuItem(
                    text = { Text("${ikonJenis(pilihan)}  $pilihan") },
                    onClick = {
                        onPilih(pilihan)
                        terbuka = false
                    }
                )
            }
        }
    }
}

@Composable
private fun PilihanStatus(
    label: String,
    dipilih: Boolean,
    onPilih: () -> Unit,
    enabled: Boolean
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = dipilih, onClick = onPilih, enabled = enabled)
        Text(text = label, color = CoklatTua)
    }
}