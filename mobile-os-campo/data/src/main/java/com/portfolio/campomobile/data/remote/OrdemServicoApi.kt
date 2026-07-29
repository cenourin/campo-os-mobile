package com.portfolio.campomobile.data.remote

import com.portfolio.campomobile.data.remote.dto.ConcluirOrdemRequestDto
import com.portfolio.campomobile.data.remote.dto.OrdemServicoDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path

/**
 * Contrato REST consumido pelo app. O backend real não faz parte deste repositório — em modo
 * demonstração (padrão, ver BuildConfig.DEMO_MODE) o app usa FakeOrdemServicoDataSource, que
 * implementa a mesma interface [OrdemServicoRemoteDataSource] sem depender desta API.
 */
interface OrdemServicoApi {

    @GET("api/v1/tecnicos/{tecnicoId}/ordens")
    suspend fun listarOrdens(@Path("tecnicoId") tecnicoId: String): List<OrdemServicoDto>

    @PATCH("api/v1/ordens/{ordemId}/iniciar")
    suspend fun iniciarAtendimento(@Path("ordemId") ordemId: String): OrdemServicoDto

    @PATCH("api/v1/ordens/{ordemId}/concluir")
    suspend fun concluirOrdem(
        @Path("ordemId") ordemId: String,
        @Body request: ConcluirOrdemRequestDto,
    ): OrdemServicoDto
}
