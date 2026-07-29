package com.portfolio.campomobile.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.portfolio.campomobile.data.local.db.CampoMobileDatabase
import com.portfolio.campomobile.data.mapper.toEntity
import com.portfolio.campomobile.data.remote.OrdemServicoRemoteDataSource
import com.portfolio.campomobile.data.remote.dto.ClienteDto
import com.portfolio.campomobile.data.remote.dto.ItemOrdemServicoDto
import com.portfolio.campomobile.data.remote.dto.OrdemServicoDto
import com.portfolio.campomobile.domain.model.StatusOS
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val TECNICO_ID = "tec-1"

private class FakeRemoteDataSource : OrdemServicoRemoteDataSource {
    var falharProximaChamada = false

    override suspend fun listarOrdens(tecnicoId: String): List<OrdemServicoDto> = emptyList()

    override suspend fun iniciarAtendimento(ordemId: String): OrdemServicoDto {
        if (falharProximaChamada) error("Falha simulada de rede")
        return dtoDeTeste(ordemId, StatusOS.EM_ANDAMENTO)
    }

    override suspend fun concluirOrdem(
        ordemId: String,
        observacao: String,
        concluidaEmEpochMillis: Long,
        checksum: String,
    ): OrdemServicoDto {
        if (falharProximaChamada) error("Falha simulada de rede")
        return dtoDeTeste(ordemId, StatusOS.CONCLUIDA).copy(
            observacaoConclusao = observacao,
            concluidaEmEpochMillis = concluidaEmEpochMillis,
            checksumConclusao = checksum,
        )
    }
}

private fun dtoDeTeste(id: String, status: StatusOS) = OrdemServicoDto(
    id = id,
    cliente = ClienteDto("cli-1", "Cliente Teste", "Endereço Teste", "62999990000"),
    itens = listOf(ItemOrdemServicoDto("item-1", "Item Teste", 1)),
    status = status.name,
    criadaEmEpochMillis = 0L,
)

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class OrdemServicoRepositoryImplTest {

    private lateinit var database: CampoMobileDatabase
    private lateinit var remoteDataSource: FakeRemoteDataSource
    private lateinit var repository: OrdemServicoRepositoryImpl

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), CampoMobileDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        remoteDataSource = FakeRemoteDataSource()
        repository = OrdemServicoRepositoryImpl(database.ordemServicoDao(), remoteDataSource)
    }

    @After
    fun tearDown() {
        database.close()
    }

    private suspend fun semear(status: StatusOS = StatusOS.ABERTA) {
        database.ordemServicoDao().upsert(dtoDeTeste("os-1", status).toEntity(TECNICO_ID))
    }

    @Test
    fun `iniciar atendimento marca a OS como pendente de sincronizacao`() = runTest {
        semear(StatusOS.ABERTA)

        val resultado = repository.iniciarAtendimento("os-1")

        assertTrue(resultado.isSuccess)
        assertEquals(StatusOS.EM_ANDAMENTO, resultado.getOrThrow().status)
        assertTrue(resultado.getOrThrow().pendenteSincronizacao)
    }

    @Test
    fun `iniciar atendimento em OS concluida falha`() = runTest {
        semear(StatusOS.CONCLUIDA)

        val resultado = repository.iniciarAtendimento("os-1")

        assertTrue(resultado.isFailure)
    }

    @Test
    fun `sincronizar pendencias confirma junto ao backend e limpa a flag`() = runTest {
        semear(StatusOS.ABERTA)
        repository.iniciarAtendimento("os-1")

        val resultado = repository.sincronizarPendencias()

        assertEquals(1, resultado.getOrThrow())
        val quantidadePendenteApos = database.ordemServicoDao().listarPendentes().size
        assertEquals(0, quantidadePendenteApos)
    }

    @Test
    fun `sincronizacao mantem a pendencia quando o backend falha`() = runTest {
        semear(StatusOS.ABERTA)
        repository.iniciarAtendimento("os-1")
        remoteDataSource.falharProximaChamada = true

        val resultado = repository.sincronizarPendencias()

        assertEquals(0, resultado.getOrThrow())
        assertFalse(database.ordemServicoDao().listarPendentes().isEmpty())
    }
}
