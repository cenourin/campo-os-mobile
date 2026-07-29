package com.portfolio.campomobile.domain.usecase

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class AtualizarOrdensDoTecnicoUseCaseTest {

    @Test
    fun `delega a atualizacao para o repositorio`() = runTest {
        val repository = FakeOrdemServicoRepository()
        val useCase = AtualizarOrdensDoTecnicoUseCase(repository)

        val resultado = useCase("tec-1")

        assertTrue(resultado.isSuccess)
    }
}
