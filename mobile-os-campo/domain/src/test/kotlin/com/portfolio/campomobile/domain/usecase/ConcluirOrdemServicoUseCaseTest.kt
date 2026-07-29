package com.portfolio.campomobile.domain.usecase

import com.portfolio.campomobile.domain.model.StatusOS
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ConcluirOrdemServicoUseCaseTest {

    private lateinit var repository: FakeOrdemServicoRepository
    private lateinit var checksumGenerator: FakeChecksumGenerator
    private lateinit var useCase: ConcluirOrdemServicoUseCase

    @Before
    fun setUp() {
        repository = FakeOrdemServicoRepository()
        checksumGenerator = FakeChecksumGenerator(valorFixo = "abc123")
        useCase = ConcluirOrdemServicoUseCase(repository, checksumGenerator)
    }

    @Test
    fun `rejeita observacao em branco sem gerar checksum`() = runTest {
        val resultado = useCase(ordemId = "os-1", observacao = "   ")

        assertTrue(resultado.isFailure)
        assertEquals(null, checksumGenerator.ultimaEntrada)
    }

    @Test
    fun `gera checksum a partir do id, observacao e instante, e delega ao repositorio`() = runTest {
        val resultado = useCase(ordemId = "os-1", observacao = "Peça substituída, sistema testado.")

        assertTrue(resultado.isSuccess)
        val ordem = resultado.getOrThrow()
        assertEquals(StatusOS.CONCLUIDA, ordem.status)
        assertEquals("abc123", ordem.checksumConclusao)
        assertEquals("abc123", repository.ultimoChecksumRecebido)
        assertEquals("Peça substituída, sistema testado.", repository.ultimaObservacaoRecebida)
        assertTrue(checksumGenerator.ultimaEntrada!!.startsWith("os-1|Peça substituída, sistema testado.|"))
    }
}
