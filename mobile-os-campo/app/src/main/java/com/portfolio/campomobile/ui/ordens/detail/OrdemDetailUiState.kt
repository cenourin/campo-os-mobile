package com.portfolio.campomobile.ui.ordens.detail

import com.portfolio.campomobile.domain.model.OrdemServico

data class OrdemDetailUiState(
    val ordem: OrdemServico? = null,
    val observacaoDigitada: String = "",
    val carregandoAcao: Boolean = false,
    val erro: String? = null,
)
