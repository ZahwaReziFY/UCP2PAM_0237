package com.example.ternakku.view

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.ikonJenis
import com.example.ternakku.modeldata.kategoriJenis
import com.example.ternakku.ui.theme.CoklatTanah
import com.example.ternakku.ui.theme.CoklatTua
import com.example.ternakku.ui.theme.KremTerang
import com.example.ternakku.ui.theme.KuningKartu
import com.example.ternakku.ui.theme.MerahBata
import com.example.ternakku.ui.theme.OranyeAksen
import com.example.ternakku.uicontroller.route.DestinasiHome
import com.example.ternakku.viewmodel.HomeViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.StatusUiHewan
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navigateToItemEntry: () -> Unit,
    onDetailClick: (Int) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val username by viewModel.username.collectAsStateWithLifecycle()

    var tampilDialogLogout by remember { mutableStateOf(false) }
    var hewanAkanDihapus by remember { mutableStateOf<DataHewan?>(null) }

    // Muat ulang setiap kali Home tampil (setelah tambah/edit/hapus)
    LaunchedEffect(Unit) {
        viewModel.loadHewan()
    }

    // Token kadaluarsa -> logout otomatis
    val sesiBerakhir = viewModel.sesiBerakhir
    LaunchedEffect(sesiBerakhir) {
        if (sesiBerakhir) {
            Toast.makeText(context, "Sesi berakhir, silakan login ulang", Toast.LENGTH_LONG).show()
            viewModel.logout(onLogout)
        }
    }

    val pesanSnackbar = viewModel.pesanSnackbar
    LaunchedEffect(pesanSnackbar) {
        if (pesanSnackbar != null) {
            snackbarHostState.showSnackbar(pesanSnackbar)
            viewModel.pesanSudahDitampilkan()
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiHome.titleRes),
                canNavigateBack = false,
                scrollBehavior = scrollBehavior,
                actions = {
                    IconButton(onClick = { tampilDialogLogout = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = stringResource(R.string.logout)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigateToItemEntry,
                containerColor = OranyeAksen,
                contentColor = KremTerang,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.entry_hewan)
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LatarTernakBox(modifier = Modifier.padding(innerPadding)) {
            when (val status = viewModel.listHewan) {
                is StatusUiHewan.Loading -> OnLoading()
                is StatusUiHewan.Error -> OnError(
                    pesan = status.pesan,
                    retryAction = viewModel::loadHewan
                )
                is StatusUiHewan.Success -> DashboardHewan(
                    semuaHewan = status.hewan,
                    hewanTampil = viewModel.saringHewan(status.hewan),
                    username = username,
                    kataKunci = viewModel.kataKunci,
                    filterStatus = viewModel.filterStatus,
                    filterJenis = viewModel.filterJenis,
                    adaFilter = viewModel.adaFilter,
                    onKataKunciChange = viewModel::updateKataKunci,
                    onFilterStatus = viewModel::updateFilterStatus,
                    onFilterJenis = viewModel::updateFilterJenis,
                    onResetFilter = viewModel::resetFilter,
                    onDetailClick = onDetailClick,
                    onDeleteClick = { hewanAkanDihapus = it }
                )
            }
        }
    }

    // Dialog konfirmasi hapus
    hewanAkanDihapus?.let { hewan ->
        DialogKonfirmasiHapus(
            namaHewan = hewan.nama,
            onConfirm = {
                hewanAkanDihapus = null
                viewModel.hapusHewan(hewan.id)
            },
            onDismiss = { hewanAkanDihapus = null }
        )
    }

    // Dialog konfirmasi logout
    if (tampilDialogLogout) {
        AlertDialog(
            onDismissRequest = { tampilDialogLogout = false },
            title = { Text(stringResource(R.string.logout)) },
            text = { Text("Apakah Anda yakin ingin keluar?") },
            confirmButton = {
                TextButton(onClick = {
                    tampilDialogLogout = false
                    viewModel.logout(onLogout)
                }) {
                    Text(stringResource(R.string.yes), color = MerahBata, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilDialogLogout = false }) {
                    Text(stringResource(R.string.no))
                }
            }
        )
    }
}

// Seluruh isi Home dalam satu daftar yang bisa di-scroll
@Composable
fun DashboardHewan(
    semuaHewan: List<DataHewan>,
    hewanTampil: List<DataHewan>,
    username: String,
    kataKunci: String,
    filterStatus: String?,
    filterJenis: String?,
    adaFilter: Boolean,
    onKataKunciChange: (String) -> Unit,
    onFilterStatus: (String?) -> Unit,
    onFilterJenis: (String?) -> Unit,
    onResetFilter: () -> Unit,
    onDetailClick: (Int) -> Unit,
    onDeleteClick: (DataHewan) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = if (username.isNotBlank()) "Halo, $username! 👋" else "Halo! 👋",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = KremTerang
                )
                Text(
                    text = "Pantau dan kelola katalog ternakmu",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KremTerang
                )
            }
        }

        item { RingkasanKatalog(semuaHewan = semuaHewan) }

        item {
            KolomPencarian(
                kataKunci = kataKunci,
                onKataKunciChange = onKataKunciChange,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item { FilterStatusChips(filterStatus = filterStatus, onFilterStatus = onFilterStatus) }

        if (semuaHewan.isNotEmpty()) {
            item {
                FilterJenisChips(
                    semuaHewan = semuaHewan,
                    filterJenis = filterJenis,
                    onFilterJenis = onFilterJenis
                )
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Menampilkan ${hewanTampil.size} dari ${semuaHewan.size} hewan",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = CoklatTua,
                    modifier = Modifier.weight(1f)
                )
                if (adaFilter) {
                    TextButton(onClick = onResetFilter) { Text("Reset filter") }
                }
            }
        }

        if (hewanTampil.isEmpty()) {
            item {
                Text(
                    text = if (semuaHewan.isEmpty()) stringResource(R.string.deskripsi_no_item)
                    else "Tidak ada hewan yang cocok dengan filter",
                    textAlign = TextAlign.Center,
                    color = CoklatTua,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp)
                )
            }
        } else {
            items(items = hewanTampil, key = { it.id }) { hewan ->
                HewanCard(
                    hewan = hewan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onDetailClick(hewan.id) },
                    onDeleteClick = { onDeleteClick(hewan) }
                )
            }
        }
    }
}

// Kartu ringkasan: total, tersedia, terjual, dan nilai stok
@Composable
fun RingkasanKatalog(semuaHewan: List<DataHewan>, modifier: Modifier = Modifier) {
    val tersedia = semuaHewan.count { it.status == "tersedia" }
    val terjual = semuaHewan.count { it.status == "terjual" }
    val nilaiStok = semuaHewan
        .filter { it.status == "tersedia" }
        .sumOf { it.harga.toLong() }
    val nilaiStokTeks = "Rp " + NumberFormat
        .getNumberInstance(Locale.forLanguageTag("id-ID"))
        .format(nilaiStok)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KartuRingkasan("📋", "Total", semuaHewan.size, Modifier.weight(1f))
            KartuRingkasan("✅", "Tersedia", tersedia, Modifier.weight(1f))
            KartuRingkasan("🤝", "Terjual", terjual, Modifier.weight(1f))
        }
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = KremTerang),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "💰 Nilai stok tersedia",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CoklatTanah,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = nilaiStokTeks,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CoklatTua
                )
            }
        }
    }
}

@Composable
fun KartuRingkasan(ikon: String, judul: String, jumlah: Int, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = KuningKartu),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = ikon, style = MaterialTheme.typography.titleLarge)
            Text(
                text = jumlah.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = CoklatTua
            )
            Text(text = judul, style = MaterialTheme.typography.labelMedium, color = CoklatTanah)
        }
    }
}

// Chip filter status: Semua / Tersedia / Terjual
@Composable
fun FilterStatusChips(
    filterStatus: String?,
    onFilterStatus: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val pilihan = listOf(null to "Semua", "tersedia" to "Tersedia", "terjual" to "Terjual")
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        pilihan.forEach { (nilai, label) ->
            ChipTernak(label = label, dipilih = filterStatus == nilai) { onFilterStatus(nilai) }
        }
    }
}

// Chip filter jenis, dibuat dari jenis yang ada di data, lengkap dengan jumlahnya
@Composable
fun FilterJenisChips(
    semuaHewan: List<DataHewan>,
    filterJenis: String?,
    onFilterJenis: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val jumlahPerJenis = semuaHewan.groupingBy { kategoriJenis(it.jenis) }.eachCount()
    LazyRow(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            ChipTernak(label = "🐾 Semua jenis", dipilih = filterJenis == null) { onFilterJenis(null) }
        }
        items(jumlahPerJenis.keys.sorted()) { jenis ->
            ChipTernak(
                label = "${ikonJenis(jenis)} $jenis (${jumlahPerJenis[jenis]})",
                dipilih = filterJenis == jenis
            ) { onFilterJenis(jenis) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChipTernak(label: String, dipilih: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = dipilih,
        onClick = onClick,
        label = { Text(label) },
        shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = KremTerang,
            labelColor = CoklatTua,
            selectedContainerColor = CoklatTanah,
            selectedLabelColor = KremTerang
        )
    )
}

@Composable
fun KolomPencarian(
    kataKunci: String,
    onKataKunciChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = kataKunci,
        onValueChange = onKataKunciChange,
        placeholder = { Text("Cari nama atau jenis hewan") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (kataKunci.isNotEmpty()) {
                IconButton(onClick = { onKataKunciChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = KremTerang,
            unfocusedContainerColor = KremTerang
        ),
        modifier = modifier
    )
}

@Composable
fun HewanCard(
    hewan: DataHewan,
    modifier: Modifier = Modifier,
    onDeleteClick: () -> Unit = {}
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = KuningKartu),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarHewan(jenis = hewan.jenis)
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CoklatTua,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = hewan.jenis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CoklatTanah
                )
                Text(
                    text = formatRupiah(hewan.harga),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = CoklatTua
                )
                ChipStatus(status = hewan.status)
            }
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.delete),
                    tint = MerahBata
                )
            }
        }
    }
}