package com.portfolio.campomobile.data.remote.fake

import com.portfolio.campomobile.domain.model.StatusOS
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class FakeOrdemServicoDataSourceTest {

    @Test
    fun `lista as tres OS de demonstracao`() = runTest {
        val dataSource = FakeOrdemServicoDataSource()

        val ordens = dataSource.listarOrdens("tec-demo-1")

        assertEquals(3, ordens.size)
    }

    @Test
    fun `iniciar atendimento muda o status para EM_ANDAMENTO`() = runTest {
        val dataSource = FakeOrdemServicoDataSource()

        val atualizada = dataSource.iniciarAtendimento("os-1001")

        assertEquals(StatusOS.EM_ANDAMENTO.name, atualizada.status)
    }

    @Test
    fun `concluir ordem preenche observacao, checksum e instante de conclusao`() = runTest {
        val dataSource = FakeOrdemServicoDataSource()

        val atualizada = dataSource.concluirOrdem(
            ordemId = "os-1003",
            observacao = "Instalação concluída e testada.",
            concluidaEmEpochMillis = 1_752_100_000_000L,
            checksum = "deadbeefcafef00d",
        )

        assertEquals(StatusOS.CONCLUIDA.name, atualizada.status)
        assertEquals("Instalação concluída e testada.", atualizada.observacaoConclusao)
        assertEquals("deadbeefcafef00d", atualizada.checksumConclusao)
        assertEquals(1_752_100_000_000L, atualizada.concluidaEmEpochMillis)
    }

    @Test
    fun `operar sobre OS inexistente lanca excecao`() = runTest {
        val dataSource = FakeOrdemServicoDataSource()

        assertThrows(IllegalStateException::class.java) {
            runTest { dataSource.iniciarAtendimento("os-inexistente") }
        }
    }
}
