package com.portfolio.campomobile.data.repository

import com.portfolio.campomobile.data.local.dao.OrdemServicoDao
import com.portfolio.campomobile.data.mapper.toDomain
import com.portfolio.campomobile.data.mapper.toEntity
import com.portfolio.campomobile.data.remote.OrdemServicoRemoteDataSource
import com.portfolio.campomobile.domain.model.OrdemServico
import com.portfolio.campomobile.domain.model.StatusOS
import com.portfolio.campomobile.domain.repository.OrdemServicoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class OrdemServicoRepositoryImpl @Inject constructor(
    private val dao: OrdemServicoDao,
    private val remoteDataSource: OrdemServicoRemoteDataSource,
) : OrdemServicoRepository {

    override fun observarOrdensDoTecnico(tecnicoId: String): Flow<List<OrdemServico>> =
        dao.observarPorTecnico(tecnicoId).map { entidades -> entidades.map { it.toDomain() } }

    override fun observarQuantidadePendente(): Flow<Int> = dao.observarQuantidadePendente()

    override suspend fun atualizarOrdensDoTecnico(tecnicoId: String): Result<Unit> = runCatching {
        val remotas = remoteDataSource.listarOrdens(tecnicoId)
        dao.upsertTodas(remotas.map { it.toEntity(tecnicoId) })
    }

    override suspend fun iniciarAtendimento(ordemId: String): Result<OrdemServico> = runCatching {
        val local = dao.buscarPorId(ordemId) ?: error("OS '$ordemId' não encontrada no cache local.")
        check(StatusOS.valueOf(local.status).podeTransicionarPara(StatusOS.EM_ANDAMENTO)) {
            "Não é possível iniciar atendimento a partir do status ${local.status}."
        }
        val atualizada = local.copy(status = StatusOS.EM_ANDAMENTO.name, pendenteSincronizacao = true)
        dao.upsert(atualizada)
        atualizada.toDomain()
    }

    override suspend fun concluirOrdem(
        ordemId: String,
        observacao: String,
        concluidaEmEpochMillis: Long,
        checksum: String,
    ): Result<OrdemServico> = runCatching {
        val local = dao.buscarPorId(ordemId) ?: error("OS '$ordemId' não encontrada no cache local.")
        check(StatusOS.valueOf(local.status).podeTransicionarPara(StatusOS.CONCLUIDA)) {
            "Não é possível concluir a partir do status ${local.status}."
        }
        val atualizada = local.copy(
            status = StatusOS.CONCLUIDA.name,
            observacaoConclusao = observacao,
            concluidaEmEpochMillis = concluidaEmEpochMillis,
            checksumConclusao = checksum,
            pendenteSincronizacao = true,
        )
        dao.upsert(atualizada)
        atualizada.toDomain()
    }

    override suspend fun sincronizarPendencias(): Result<Int> = runCatching {
        val pendentes = dao.listarPendentes()
        var confirmadas = 0

        for (entidade in pendentes) {
            val dtoAtualizado = runCatching {
                when (StatusOS.valueOf(entidade.status)) {
                    StatusOS.EM_ANDAMENTO -> remoteDataSource.iniciarAtendimento(entidade.id)
                    StatusOS.CONCLUIDA -> remoteDataSource.concluirOrdem(
                        ordemId = entidade.id,
                        observacao = entidade.observacaoConclusao.orEmpty(),
                        concluidaEmEpochMillis = entidade.concluidaEmEpochMillis ?: 0L,
                        checksum = entidade.checksumConclusao.orEmpty(),
                    )
                    else -> null
                }
            }.getOrNull() ?: continue

            dao.upsert(dtoAtualizado.toEntity(entidade.tecnicoId, pendenteSincronizacao = false))
            confirmadas++
        }

        confirmadas
    }
}
