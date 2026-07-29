package com.portfolio.campomobile.domain.usecase

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObservarQuantidadePendenteUseCaseTest {

    @Test
    fun `repassa as atualizacoes de quantidade pendente`() = runTest {
        val repository = FakeOrdemServicoRepository()
        val useCase = ObservarQuantidadePendenteUseCase(repository)

        useCase().test {
            assertEquals(0, awaitItem())

            repository.quantidadePendente.value = 2

            assertEquals(2, awaitItem())
        }
    }
}
