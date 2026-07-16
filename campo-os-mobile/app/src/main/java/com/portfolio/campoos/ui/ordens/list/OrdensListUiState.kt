package com.portfolio.campoos.ui.ordens.list

import com.portfolio.campoos.domain.model.OrdemServico

data class OrdensListUiState(
    val nomeTecnico: String = "",
    val ordens: List<OrdemServico> = emptyList(),
    val quantidadePendente: Int = 0,
    val atualizando: Boolean = false,
    val erro: String? = null,
)
