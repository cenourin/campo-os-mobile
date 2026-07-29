package com.portfolio.campomobile.domain.usecase

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SincronizarPendenciasUseCaseTest {

    @Test
    fun `retorna a quantidade de pendencias confirmadas pelo repositorio`() = runTest {
        val repository = FakeOrdemServicoRepository()
        repository.proximoResultadoSincronizacao = Result.success(3)
        val useCase = SincronizarPendenciasUseCase(repository)

        val resultado = useCase()

        assertEquals(3, resultado.getOrThrow())
    }
}
