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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DataHewan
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
            Column(modifier = Modifier.fillMaxSize()) {
                Text(
                    text = if (username.isNotBlank()) "Halo, $username!" else "Halo!",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = KremTerang,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)
                )
                KolomPencarian(
                    kataKunci = viewModel.kataKunci,
                    onKataKunciChange = viewModel::updateKataKunci,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
                HomeStatus(
                    statusUi = viewModel.listHewan,
                    kataKunci = viewModel.kataKunci,
                    saringHewan = viewModel::saringHewan,
                    retryAction = viewModel::loadHewan,
                    onDetailClick = onDetailClick,
                    onDeleteClick = { hewanAkanDihapus = it },
                    modifier = Modifier.weight(1f)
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
fun HomeStatus(
    statusUi: StatusUiHewan,
    kataKunci: String,
    saringHewan: (List<DataHewan>) -> List<DataHewan>,
    retryAction: () -> Unit,
    onDetailClick: (Int) -> Unit,
    onDeleteClick: (DataHewan) -> Unit,
    modifier: Modifier = Modifier
) {
    when (statusUi) {
        is StatusUiHewan.Loading -> OnLoading(modifier = modifier)
        is StatusUiHewan.Error -> OnError(
            pesan = statusUi.pesan,
            retryAction = retryAction,
            modifier = modifier
        )
        is StatusUiHewan.Success -> {
            val hasilSaring = saringHewan(statusUi.hewan)
            when {
                statusUi.hewan.isEmpty() ->
                    PesanKosong(stringResource(R.string.deskripsi_no_item), modifier)
                hasilSaring.isEmpty() ->
                    PesanKosong("Tidak ada hewan yang cocok dengan \"$kataKunci\"", modifier)
                else -> HewanLayout(
                    hewan = hasilSaring,
                    onDetailClick = { onDetailClick(it.id) },
                    onDeleteClick = onDeleteClick,
                    modifier = modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun HewanLayout(
    hewan: List<DataHewan>,
    modifier: Modifier = Modifier,
    onDetailClick: (DataHewan) -> Unit = {},
    onDeleteClick: (DataHewan) -> Unit = {}
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items = hewan, key = { it.id }) { item ->
            HewanCard(
                hewan = item,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onDetailClick(item) },
                onDeleteClick = { onDeleteClick(item) }
            )
        }
    }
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