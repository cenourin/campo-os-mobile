package com.portfolio.campomobile.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EsquemaClaro = lightColorScheme(
    primary = VerdeCampo40,
    error = VermelhoErro40,
)

private val EsquemaEscuro = darkColorScheme(
    primary = VerdeCampo80,
    error = VermelhoErro80,
)

@Composable
fun CampoMobileTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) EsquemaEscuro else EsquemaClaro
    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}
