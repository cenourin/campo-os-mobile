package com.portfolio.campomobile.data.remote

import com.portfolio.campomobile.data.remote.dto.ConcluirOrdemRequestDto
import com.portfolio.campomobile.data.remote.dto.OrdemServicoDto
import javax.inject.Inject

class RetrofitOrdemServicoDataSource @Inject constructor(
    private val api: OrdemServicoApi,
) : OrdemServicoRemoteDataSource {

    override suspend fun listarOrdens(tecnicoId: String): List<OrdemServicoDto> =
        api.listarOrdens(tecnicoId)

    override suspend fun iniciarAtendimento(ordemId: String): OrdemServicoDto =
        api.iniciarAtendimento(ordemId)

    override suspend fun concluirOrdem(
        ordemId: String,
        observacao: String,
        concluidaEmEpochMillis: Long,
        checksum: String,
    ): OrdemServicoDto = api.concluirOrdem(
        ordemId = ordemId,
        request = ConcluirOrdemRequestDto(
            observacao = observacao,
            concluidaEmEpochMillis = concluidaEmEpochMillis,
            checksum = checksum,
        ),
    )
}
