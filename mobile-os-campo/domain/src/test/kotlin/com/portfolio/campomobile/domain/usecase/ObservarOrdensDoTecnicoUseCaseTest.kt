package com.portfolio.campomobile.domain.usecase

import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObservarOrdensDoTecnicoUseCaseTest {

    @Test
    fun `repassa as atualizacoes emitidas pelo repositorio`() = runTest {
        val repository = FakeOrdemServicoRepository()
        val useCase = ObservarOrdensDoTecnicoUseCase(repository)

        useCase("tec-1").test {
            assertEquals(1, awaitItem().size)

            repository.ordens.value = repository.ordens.value + ordemServicoDeTeste(id = "os-2")

            assertEquals(2, awaitItem().size)
        }
    }
}
