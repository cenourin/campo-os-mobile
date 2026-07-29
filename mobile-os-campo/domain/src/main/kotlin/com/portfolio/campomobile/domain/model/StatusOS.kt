package com.portfolio.campomobile.domain.model

enum class StatusOS {
    ABERTA,
    EM_ANDAMENTO,
    CONCLUIDA,
    CANCELADA;

    fun podeTransicionarPara(novoStatus: StatusOS): Boolean = when (this) {
        ABERTA -> novoStatus == EM_ANDAMENTO || novoStatus == CANCELADA
        EM_ANDAMENTO -> novoStatus == CONCLUIDA || novoStatus == CANCELADA
        CONCLUIDA, CANCELADA -> false
    }
}
