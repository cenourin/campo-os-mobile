package com.portfolio.campomobile.data.remote.fake

import com.portfolio.campomobile.data.remote.OrdemServicoRemoteDataSource
import com.portfolio.campomobile.data.remote.dto.ClienteDto
import com.portfolio.campomobile.data.remote.dto.ItemOrdemServicoDto
import com.portfolio.campomobile.data.remote.dto.OrdemServicoDto
import com.portfolio.campomobile.domain.model.StatusOS
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Data source em memória usada quando `BuildConfig.DEMO_MODE == true` (padrão). Simula latência
 * de rede e mantém um pequeno conjunto de OS de exemplo, permitindo demonstrar o app inteiro
 * (login, listagem, início/conclusão de atendimento, sincronização) sem nenhum backend real.
 */
@Singleton
class FakeOrdemServicoDataSource @Inject constructor() : OrdemServicoRemoteDataSource {

    private val mutex = Mutex()
    private val ordens = mutableListOf(
        OrdemServicoDto(
            id = "os-1001",
            cliente = ClienteDto("cli-1", "Padaria Bom Trigo", "Av. Central, 450 - Setor Sul", "(62) 3222-1000"),
            itens = listOf(ItemOrdemServicoDto("item-1", "Manutenção de forno industrial", 1)),
            status = StatusOS.ABERTA.name,
            criadaEmEpochMillis = 1_752_000_000_000L,
        ),
        OrdemServicoDto(
            id = "os-1002",
            cliente = ClienteDto("cli-2", "Mercado Boa Vista", "Rua das Flores, 120 - Centro", "(62) 3222-2000"),
            itens = listOf(
                ItemOrdemServicoDto("item-2", "Troca de compressor da câmara fria", 1),
                ItemOrdemServicoDto("item-3", "Verificação de instalação elétrica", 1),
            ),
            status = StatusOS.ABERTA.name,
            criadaEmEpochMillis = 1_752_010_000_000L,
        ),
        OrdemServicoDto(
            id = "os-1003",
            cliente = ClienteDto("cli-3", "Farmácia Vida Nova", "Av. Norte, 88 - Setor Norte", "(62) 3222-3000"),
            itens = listOf(ItemOrdemServicoDto("item-4", "Instalação de ar-condicionado", 2)),
            status = StatusOS.EM_ANDAMENTO.name,
            criadaEmEpochMillis = 1_751_900_000_000L,
        ),
    )

    override suspend fun listarOrdens(tecnicoId: String): List<OrdemServicoDto> = mutex.withLock {
        delay(LATENCIA_SIMULADA_MS)
        ordens.toList()
    }

    override suspend fun iniciarAtendimento(ordemId: String): OrdemServicoDto = mutex.withLock {
        delay(LATENCIA_SIMULADA_MS)
        atualizar(ordemId) { it.copy(status = StatusOS.EM_ANDAMENTO.name) }
    }

    override suspend fun concluirOrdem(
        ordemId: String,
        observacao: String,
        concluidaEmEpochMillis: Long,
        checksum: String,
    ): OrdemServicoDto = mutex.withLock {
        delay(LATENCIA_SIMULADA_MS)
        atualizar(ordemId) {
            it.copy(
                status = StatusOS.CONCLUIDA.name,
                observacaoConclusao = observacao,
                concluidaEmEpochMillis = concluidaEmEpochMillis,
                checksumConclusao = checksum,
            )
        }
    }

    private fun atualizar(ordemId: String, transformar: (OrdemServicoDto) -> OrdemServicoDto): OrdemServicoDto {
        val indice = ordens.indexOfFirst { it.id == ordemId }
        check(indice >= 0) { "OS '$ordemId' não encontrada no data source fake." }
        val atualizada = transformar(ordens[indice])
        ordens[indice] = atualizada
        return atualizada
    }

    private companion object {
        const val LATENCIA_SIMULADA_MS = 400L
    }
}
