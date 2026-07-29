package com.portfolio.campomobile.domain.repository

import com.portfolio.campomobile.domain.model.OrdemServico
import kotlinx.coroutines.flow.Flow

interface OrdemServicoRepository {

    /** Emite a lista de OS do técnico a partir do cache local, atualizado a cada sincronização. */
    fun observarOrdensDoTecnico(tecnicoId: String): Flow<List<OrdemServico>>

    /** Emite a contagem de mudanças de status ainda não confirmadas pelo backend. */
    fun observarQuantidadePendente(): Flow<Int>

    /** Busca as OS do técnico no backend (real ou fake, conforme o modo) e atualiza o cache local. */
    suspend fun atualizarOrdensDoTecnico(tecnicoId: String): Result<Unit>

    suspend fun iniciarAtendimento(ordemId: String): Result<OrdemServico>

    suspend fun concluirOrdem(
        ordemId: String,
        observacao: String,
        concluidaEmEpochMillis: Long,
        checksum: String,
    ): Result<OrdemServico>

    /** Reenvia ao backend as mudanças de status feitas offline. Retorna quantas foram confirmadas. */
    suspend fun sincronizarPendencias(): Result<Int>
}
