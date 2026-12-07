package com.example.ternakku.view

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.ui.theme.CoklatMuda
import com.example.ternakku.ui.theme.CoklatTanah
import com.example.ternakku.ui.theme.CoklatTua
import com.example.ternakku.ui.theme.KremTerang
import com.example.ternakku.ui.theme.KuningKartu
import com.example.ternakku.ui.theme.MerahBata
import com.example.ternakku.ui.theme.OranyeAksen
import com.example.ternakku.uicontroller.route.DestinasiDetail
import com.example.ternakku.viewmodel.DetailViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.StatusSimpan
import com.example.ternakku.viewmodel.StatusUIDetail

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailHewanScreen(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val statusUi = viewModel.statusUIDetail
    val statusHapus = viewModel.statusHapus
    var tampilDialogHapus by rememberSaveable { mutableStateOf(false) }

    // Muat ulang setiap kali Detail tampil (misal setelah kembali dari Edit)
    LaunchedEffect(Unit) {
        viewModel.getSatuHewan()
    }

    LaunchedEffect(statusHapus) {
        when (statusHapus) {
            is StatusSimpan.Sukses -> {
                Toast.makeText(context, statusHapus.pesan, Toast.LENGTH_SHORT).show()
                viewModel.resetStatusHapus()
                navigateBack()
            }
            is StatusSimpan.Error -> {
                Toast.makeText(context, statusHapus.pesan, Toast.LENGTH_LONG).show()
                viewModel.resetStatusHapus()
            }
            else -> {}
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiDetail.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            if (statusUi is StatusUIDetail.Success) {
                FloatingActionButton(
                    onClick = { navigateToEditItem(statusUi.satuHewan.id) },
                    containerColor = OranyeAksen,
                    contentColor = KremTerang,
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.update)
                    )
                }
            }
        }
    ) { innerPadding ->
        LatarTernakBox(modifier = Modifier.padding(innerPadding)) {
            when (statusUi) {
                is StatusUIDetail.Loading -> OnLoading()
                is StatusUIDetail.Error -> OnError(
                    pesan = statusUi.pesan,
                    retryAction = viewModel::getSatuHewan
                )
                is StatusUIDetail.Success -> DetailHewanBody(
                    hewan = statusUi.satuHewan,
                    sedangMenghapus = statusHapus is StatusSimpan.Loading,
                    onDeleteClick = { tampilDialogHapus = true },
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                )
            }
        }
    }

    if (tampilDialogHapus && statusUi is StatusUIDetail.Success) {
        DialogKonfirmasiHapus(
            namaHewan = statusUi.satuHewan.nama,
            onConfirm = {
                tampilDialogHapus = false
                viewModel.hapusHewan()
            },
            onDismiss = { tampilDialogHapus = false }
        )
    }
}

@Composable
fun DetailHewanBody(
    hewan: DataHewan,
    sedangMenghapus: Boolean,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = KuningKartu),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarHewan(jenis = hewan.jenis, ukuran = 64.dp)
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(
                            text = hewan.nama,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = CoklatTua
                        )
                        Text(text = hewan.jenis, color = CoklatTanah)
                    }
                }
                HorizontalDivider(color = CoklatMuda.copy(alpha = 0.4f))

                BarisDetail(stringResource(R.string.nama1), hewan.nama)
                BarisDetail(stringResource(R.string.jenis1), hewan.jenis)
                BarisDetail(
                    stringResource(R.string.tanggal_lahir1),
                    formatTanggalIndonesia(hewan.tanggalLahir)
                )
                BarisDetail(stringResource(R.string.harga1), formatRupiah(hewan.harga))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.status1),
                        color = CoklatTanah,
                        modifier = Modifier.weight(1f)
                    )
                    ChipStatus(status = hewan.status)
                }
            }
        }

        OutlinedButton(
            onClick = onDeleteClick,
            enabled = !sedangMenghapus,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MerahBata),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = KremTerang,
                contentColor = MerahBata
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (sedangMenghapus) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = MerahBata,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(Icons.Default.Delete, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.delete), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun BarisDetail(label: String, nilai: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = CoklatTanah,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = nilai,
            fontWeight = FontWeight.SemiBold,
            color = CoklatTua,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.5f)
        )
    }
}