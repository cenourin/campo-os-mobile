package com.portfolio.campomobile.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PendingSyncBanner(
    quantidadePendente: Int,
    aoClicarSincronizar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (quantidadePendente <= 0) return

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (quantidadePendente == 1) {
                    "1 atualização aguardando sincronização"
                } else {
                    "$quantidadePendente atualizações aguardando sincronização"
                },
                style = MaterialTheme.typography.bodyMedium,
            )
            TextButton(onClick = aoClicarSincronizar) {
                Text("Sincronizar agora")
            }
        }
    }
}
