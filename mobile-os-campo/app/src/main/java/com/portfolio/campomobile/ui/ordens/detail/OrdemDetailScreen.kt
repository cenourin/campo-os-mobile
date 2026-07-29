package com.portfolio.campomobile.ui.ordens.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.portfolio.campomobile.domain.model.ItemOrdemServico
import com.portfolio.campomobile.domain.model.OrdemServico
import com.portfolio.campomobile.domain.model.StatusOS
import com.portfolio.campomobile.ui.components.StatusChip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdemDetailScreen(
    aoVoltar: () -> Unit,
    viewModel: OrdemDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val ordem = uiState.ordem

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(ordem?.cliente?.nome ?: "Ordem de serviço") },
                navigationIcon = {
                    TextButton(onClick = aoVoltar) { Text("Voltar") }
                },
            )
        },
    ) { paddingInterno ->
        if (ordem == null) {
            Text(
                text = "Carregando…",
                modifier = Modifier.padding(paddingInterno).padding(16.dp),
            )
            return@Scaffold
        }

        Column(modifier = Modifier.fillMaxSize().padding(paddingInterno).padding(16.dp)) {
            StatusChip(status = ordem.status)

            Text(
                text = ordem.cliente.endereco,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(text = ordem.cliente.telefone, style = MaterialTheme.typography.bodyMedium)

            Text(
                text = "Itens de serviço",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
            )
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(ordem.itens, key = ItemOrdemServico::id) { item ->
                    Text("• ${item.descricao} (x${item.quantidade})", style = MaterialTheme.typography.bodyMedium)
                }
            }

            uiState.erro?.let { mensagem ->
                Text(
                    text = mensagem,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }

            AcoesDaOrdem(
                ordem = ordem,
                observacaoDigitada = uiState.observacaoDigitada,
                carregandoAcao = uiState.carregandoAcao,
                aoMudarObservacao = viewModel::aoMudarObservacao,
                aoIniciarAtendimento = viewModel::iniciarAtendimento,
                aoConcluirOrdem = viewModel::concluirOrdem,
            )
        }
    }
}

@Composable
private fun AcoesDaOrdem(
    ordem: OrdemServico,
    observacaoDigitada: String,
    carregandoAcao: Boolean,
    aoMudarObservacao: (String) -> Unit,
    aoIniciarAtendimento: () -> Unit,
    aoConcluirOrdem: () -> Unit,
) {
    when (ordem.status) {
        StatusOS.ABERTA -> {
            Button(
                onClick = aoIniciarAtendimento,
                enabled = !carregandoAcao,
                modifier = Modifier.padding(top = 16.dp),
            ) {
                Text("Iniciar atendimento")
            }
        }

        StatusOS.EM_ANDAMENTO -> {
            OutlinedTextField(
                value = observacaoDigitada,
                onValueChange = aoMudarObservacao,
                label = { Text("Observação de conclusão") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
            )
            Button(
                onClick = aoConcluirOrdem,
                enabled = !carregandoAcao && observacaoDigitada.isNotBlank(),
                modifier = Modifier.padding(top = 12.dp),
            ) {
                Text("Concluir OS")
            }
        }

        StatusOS.CONCLUIDA -> {
            Text(
                text = "Concluída em campo. Observação: ${ordem.observacaoConclusao}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 16.dp),
            )
            Text(
                text = "Checksum de integridade: ${ordem.checksumConclusao}",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        StatusOS.CANCELADA -> {
            Text(
                text = "Esta ordem de serviço foi cancelada.",
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
}
