package com.portfolio.campoos.ui.ordens.detail

import com.portfolio.campoos.domain.model.OrdemServico

data class OrdemDetailUiState(
    val ordem: OrdemServico? = null,
    val observacaoDigitada: String = "",
    val carregandoAcao: Boolean = false,
    val erro: String? = null,
)
