package com.portfolio.campomobile.domain.usecase

import com.portfolio.campomobile.domain.model.StatusOS
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IniciarAtendimentoUseCaseTest {

    @Test
    fun `move OS aberta para em andamento`() = runTest {
        val repository = FakeOrdemServicoRepository()
        val useCase = IniciarAtendimentoUseCase(repository)

        val resultado = useCase("os-1")

        assertTrue(resultado.isSuccess)
        assertEquals(StatusOS.EM_ANDAMENTO, resultado.getOrThrow().status)
    }

    @Test
    fun `falha ao iniciar OS ja concluida`() = runTest {
        val repository = FakeOrdemServicoRepository()
        repository.ordens.value = listOf(ordemServicoDeTeste(status = StatusOS.CONCLUIDA))
        val useCase = IniciarAtendimentoUseCase(repository)

        val resultado = useCase("os-1")

        assertTrue(resultado.isFailure)
    }
}
