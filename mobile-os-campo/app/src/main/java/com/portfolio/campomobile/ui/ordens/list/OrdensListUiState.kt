package com.portfolio.campomobile.ui.ordens.list

import com.portfolio.campomobile.domain.model.OrdemServico

data class OrdensListUiState(
    val nomeTecnico: String = "",
    val ordens: List<OrdemServico> = emptyList(),
    val quantidadePendente: Int = 0,
    val atualizando: Boolean = false,
    val erro: String? = null,
)
