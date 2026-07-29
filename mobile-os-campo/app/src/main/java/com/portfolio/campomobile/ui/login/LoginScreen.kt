package com.portfolio.campomobile.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.portfolio.campomobile.data.BuildConfig as DataBuildConfig
import com.portfolio.campomobile.data.remote.fake.FakeAuthDataSource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    aoLogar: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.loginRealizadoComSucesso) {
        if (uiState.loginRealizadoComSucesso) aoLogar()
    }

    Scaffold { paddingInterno ->
        ConteudoLogin(
            uiState = uiState,
            paddingInterno = paddingInterno,
            aoMudarUsuario = viewModel::aoMudarUsuario,
            aoMudarSenha = viewModel::aoMudarSenha,
            aoClicarEntrar = viewModel::entrar,
        )
    }
}

@Composable
private fun ConteudoLogin(
    uiState: LoginUiState,
    paddingInterno: PaddingValues,
    aoMudarUsuario: (String) -> Unit,
    aoMudarSenha: (String) -> Unit,
    aoClicarEntrar: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingInterno)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = "Campo OS", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Painel do técnico de campo",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 32.dp),
        )

        OutlinedTextField(
            value = uiState.usuario,
            onValueChange = aoMudarUsuario,
            label = { Text("Usuário") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
        )

        OutlinedTextField(
            value = uiState.senha,
            onValueChange = aoMudarSenha,
            label = { Text("Senha") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )

        uiState.erro?.let { mensagem ->
            Text(
                text = mensagem,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        Button(
            onClick = aoClicarEntrar,
            enabled = !uiState.carregando,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
        ) {
            if (uiState.carregando) {
                CircularProgressIndicator(modifier = Modifier.padding(vertical = 2.dp))
            } else {
                Text("Entrar")
            }
        }

        if (DataBuildConfig.DEMO_MODE) {
            TextButton(
                onClick = {
                    aoMudarUsuario(FakeAuthDataSource.USUARIO_DEMO)
                    aoMudarSenha(FakeAuthDataSource.SENHA_DEMO)
                },
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text("Preencher credenciais de demonstração")
            }
        }
    }
}
