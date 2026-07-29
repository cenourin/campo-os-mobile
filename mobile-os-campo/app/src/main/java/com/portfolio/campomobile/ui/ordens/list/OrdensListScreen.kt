package com.portfolio.campomobile.ui.ordens.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.portfolio.campomobile.domain.model.OrdemServico
import com.portfolio.campomobile.ui.components.PendingSyncBanner
import com.portfolio.campomobile.ui.components.StatusChip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdensListScreen(
    aoAbrirOrdem: (String) -> Unit,
    aoSair: () -> Unit,
    viewModel: OrdensListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Olá, ${uiState.nomeTecnico}") },
                actions = {
                    TextButton(onClick = { viewModel.sair(); aoSair() }) {
                        Text("Sair")
                    }
                },
            )
        },
    ) { paddingInterno ->
        Column(modifier = Modifier.padding(paddingInterno)) {
            PendingSyncBanner(
                quantidadePendente = uiState.quantidadePendente,
                aoClicarSincronizar = viewModel::sincronizarAgora,
            )

            if (uiState.atualizando) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    CircularProgressIndicator(modifier = Modifier.width(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Atualizando ordens de serviço…", style = MaterialTheme.typography.bodyMedium)
                }
            }

            uiState.erro?.let { mensagem ->
                Text(
                    text = mensagem,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp),
                )
            }

            if (uiState.ordens.isEmpty() && !uiState.atualizando) {
                Text(
                    text = "Nenhuma ordem de serviço atribuída no momento.",
                    modifier = Modifier.padding(16.dp),
                )
            }

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(uiState.ordens, key = { it.id }) { ordem ->
                    ItemOrdemServico(ordem = ordem, aoClicar = { aoAbrirOrdem(ordem.id) })
                }
            }
        }
    }
}

@Composable
private fun ItemOrdemServico(ordem: OrdemServico, aoClicar: () -> Unit) {
    Card(
        onClick = aoClicar,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = ordem.cliente.nome, style = MaterialTheme.typography.titleMedium)
                StatusChip(status = ordem.status)
            }
            Text(text = ordem.cliente.endereco, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "${ordem.itens.size} item(ns) de serviço",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}
