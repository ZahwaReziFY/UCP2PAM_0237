package com.example.ternakku.view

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.DetailLogin
import com.example.ternakku.modeldata.UIStateLogin
import com.example.ternakku.ui.theme.CoklatTua
import com.example.ternakku.ui.theme.KremTerang
import com.example.ternakku.ui.theme.KuningKartu
import com.example.ternakku.viewmodel.LoginViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import com.example.ternakku.viewmodel.StatusLogin

@Composable
fun LoginScreen(
    onLoginSukses: () -> Unit,
    onKeRegister: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val sudahLogin = viewModel.sudahLogin
    val statusLogin = viewModel.statusLogin

    // Token masih tersimpan -> langsung ke Home
    LaunchedEffect(sudahLogin) {
        if (sudahLogin == true) onLoginSukses()
    }
    // Login berhasil -> ke Home
    LaunchedEffect(statusLogin) {
        if (statusLogin is StatusLogin.Sukses) {
            viewModel.resetStatus()
            onLoginSukses()
        }
    }

    LatarTernakBox(modifier = modifier) {
        if (sudahLogin == false) {
            FormLogin(
                uiStateLogin = viewModel.uiStateLogin,
                statusLogin = statusLogin,
                onValueChange = viewModel::updateUiState,
                onLoginClick = viewModel::login,
                onKeRegister = onKeRegister
            )
        } else {
            // Sedang cek sesi
            CircularProgressIndicator(
                color = KremTerang,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@Composable
fun FormLogin(
    uiStateLogin: UIStateLogin,
    statusLogin: StatusLogin,
    onValueChange: (DetailLogin) -> Unit,
    onLoginClick: () -> Unit,
    onKeRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    val detail = uiStateLogin.detailLogin
    val errorEmail = uiStateLogin.errorLogin.email
    val sedangLoading = statusLogin is StatusLogin.Loading

    Column(
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))
        Text(
            text = "TernakKU",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.ExtraBold,
            color = KremTerang
        )
        Text(
            text = "Manajemen katalog peternakan",
            color = KremTerang
        )
        Spacer(Modifier.height(32.dp))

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
                    text = stringResource(R.string.login),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = CoklatTua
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
                    enabled = !sedangLoading,
                    imeAction = ImeAction.Done,
                    onDone = onLoginClick,
                    modifier = Modifier.fillMaxWidth()
                )

                if (statusLogin is StatusLogin.Error) {
                    Text(
                        text = statusLogin.pesan,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                TombolUtama(
                    teks = stringResource(R.string.login),
                    onClick = onLoginClick,
                    enabled = uiStateLogin.isEntryValid,
                    sedangLoading = sedangLoading,
                    modifier = Modifier.fillMaxWidth()
                )

                TextButton(
                    onClick = onKeRegister,
                    enabled = !sedangLoading,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(stringResource(R.string.belum_punya_akun))
                }
            }
        }
    }
}