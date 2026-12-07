package com.example.ternakku.view

import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.uicontroller.route.DestinasiEdit
import com.example.ternakku.viewmodel.EditViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.StatusSimpan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHewanScreen(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)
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
                title = stringResource(DestinasiEdit.titleRes),
                canNavigateBack = true,
                navigateUp = onNavigateUp
            )
        }
    ) { innerPadding ->
        LatarTernakBox(modifier = Modifier.padding(innerPadding)) {
            val pesanErrorMuat = viewModel.pesanErrorMuat
            when {
                viewModel.sedangMemuat -> OnLoading()
                pesanErrorMuat != null -> OnError(
                    pesan = pesanErrorMuat,
                    retryAction = viewModel::muatData
                )
                else -> EntryHewanBody(
                    uiStateHewan = viewModel.uiStateHewan,
                    statusSimpan = statusSimpan,
                    onHewanValueChange = viewModel::updateUiState,
                    onSaveClick = viewModel::simpanPerubahan,
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                )
            }
        }
    }
}