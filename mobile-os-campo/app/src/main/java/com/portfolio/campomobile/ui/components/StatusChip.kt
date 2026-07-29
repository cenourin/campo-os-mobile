package com.portfolio.campomobile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.portfolio.campomobile.domain.model.StatusOS

@Composable
fun StatusChip(status: StatusOS, modifier: Modifier = Modifier) {
    val (corFundo, corTexto, rotulo) = when (status) {
        StatusOS.ABERTA -> Triple(Color(0xFFE0E0E0), Color(0xFF424242), "Aberta")
        StatusOS.EM_ANDAMENTO -> Triple(Color(0xFFFFE0A3), Color(0xFF8A5300), "Em andamento")
        StatusOS.CONCLUIDA -> Triple(Color(0xFFC8E6C9), Color(0xFF1B5E20), "Concluída")
        StatusOS.CANCELADA -> Triple(Color(0xFFFFCDD2), Color(0xFFB71C1C), "Cancelada")
    }

    Text(
        text = rotulo,
        color = corTexto,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.labelMedium,
        modifier = modifier
            .background(corFundo, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 4.dp),
    )
}
