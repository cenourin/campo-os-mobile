package com.portfolio.campomobile.data.remote

import com.portfolio.campomobile.data.remote.dto.OrdemServicoDto

/**
 * Fonte remota de ordens de serviço. Duas implementações: [RetrofitOrdemServicoDataSource] (API
 * real) e `FakeOrdemServicoDataSource` (modo demo, em `remote/fake`) — selecionadas em
 * `di/DataSourceModule.kt` conforme `BuildConfig.DEMO_MODE`, de forma transparente para o
 * repositório, que depende apenas desta interface.
 */
interface OrdemServicoRemoteDataSource {
    suspend fun listarOrdens(tecnicoId: String): List<OrdemServicoDto>
    suspend fun iniciarAtendimento(ordemId: String): OrdemServicoDto
    suspend fun concluirOrdem(
        ordemId: String,
        observacao: String,
        concluidaEmEpochMillis: Long,
        checksum: String,
    ): OrdemServicoDto
}
