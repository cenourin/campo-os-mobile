package com.portfolio.campomobile.ui.login

data class LoginUiState(
    val usuario: String = "",
    val senha: String = "",
    val carregando: Boolean = false,
    val erro: String? = null,
    val loginRealizadoComSucesso: Boolean = false,
)
