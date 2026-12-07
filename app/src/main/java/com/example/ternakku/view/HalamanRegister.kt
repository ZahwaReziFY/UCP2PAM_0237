package com.example.ternakku.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DetailRegister
import com.example.ternakku.modeldata.UIStateRegister
import com.example.ternakku.ui.theme.CoklatTua
import com.example.ternakku.ui.theme.KremTerang
import com.example.ternakku.ui.theme.KuningKartu
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.RegisterViewModel
import com.example.ternakku.viewmodel.StatusRegister

@Composable
fun RegisterScreen(
    onRegisterSukses: () -> Unit,
    onKeLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val statusRegister = viewModel.statusRegister

    LaunchedEffect(statusRegister) {
        if (statusRegister is StatusRegister.Sukses) {
            Toast.makeText(
                context,
                "${statusRegister.pesan}. Silakan login.",
                Toast.LENGTH_SHORT
            ).show()
            viewModel.resetStatus()
            onRegisterSukses()
        }
    }

    LatarTernakBox(modifier = modifier) {
        FormRegister(
            uiStateRegister = viewModel.uiStateRegister,
            statusRegister = statusRegister,
            onValueChange = viewModel::updateUiState,
            onRegisterClick = viewModel::register,
            onKeLogin = onKeLogin
        )
    }
}

@Composable
fun FormRegister(
    uiStateRegister: UIStateRegister,
    statusRegister: StatusRegister,
    onValueChange: (DetailRegister) -> Unit,
    onRegisterClick: () -> Unit,
    onKeLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val detail = uiStateRegister.detailRegister
    val error = uiStateRegister.errorRegister
    val errorUsername = error.username
    val errorEmail = error.email
    val sedangLoading = statusRegister is StatusRegister.Loading

    Column(
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))
        Text(
            text = "Buat Akun",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = KremTerang
        )
        Text(text = "Daftar untuk mengelola katalog ternak", color = KremTerang)
        Spacer(Modifier.height(24.dp))

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = KuningKartu),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.register),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = CoklatTua
                )

                OutlinedTextField(
                    value = detail.username,
                    onValueChange = { onValueChange(detail.copy(username = it)) },
                    label = { Text(stringResource(R.string.username)) },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    isError = errorUsername != null,
                    supportingText = if (errorUsername != null) {
                        { Text(errorUsername) }
                    } else null,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    singleLine = true,
                    enabled = !sedangLoading,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = detail.email,
                    onValueChange = { onValueChange(detail.copy(email = it)) },
                    label = { Text(stringResource(R.string.email)) },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    isError = errorEmail != null,
                    supportingText = if (errorEmail != null) {
                        { Text(errorEmail) }
                    } else null,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    singleLine = true,
                    enabled = !sedangLoading,
                    modifier = Modifier.fillMaxWidth()
                )

                FieldPassword(
                    value = detail.password,
                    onValueChange = { onValueChange(detail.copy(password = it)) },
                    label = stringResource(R.string.password),
                    pesanError = error.password,
                    enabled = !sedangLoading,
                    imeAction = ImeAction.Next,
                    modifier = Modifier.fillMaxWidth()
                )

                FieldPassword(
                    value = detail.konfirmasiPassword,
                    onValueChange = { onValueChange(detail.copy(konfirmasiPassword = it)) },
                    label = "Konfirmasi Password",
                    pesanError = error.konfirmasiPassword,
                    enabled = !sedangLoading,
                    imeAction = ImeAction.Done,
                    onDone = onRegisterClick,
                    modifier = Modifier.fillMaxWidth()
                )

                if (statusRegister is StatusRegister.Error) {
                    Text(
                        text = statusRegister.pesan,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                TombolUtama(
                    teks = stringResource(R.string.register),
                    onClick = onRegisterClick,
                    enabled = uiStateRegister.isEntryValid,
                    sedangLoading = sedangLoading,
                    modifier = Modifier.fillMaxWidth()
                )

                TextButton(
                    onClick = onKeLogin,
                    enabled = !sedangLoading,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(stringResource(R.string.sudah_punya_akun))
                }
            }
        }
    }
}