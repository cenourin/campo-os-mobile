package com.portfolio.campomobile.domain.usecase

import app.cash.turbine.test
import com.portfolio.campomobile.domain.model.Tecnico
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ObservarSessaoUseCaseTest {

    @Test
    fun `emite null quando ninguem esta logado e o tecnico apos o login`() = runTest {
        val authRepository = FakeAuthRepository()
        val observarSessao = ObservarSessaoUseCase(authRepository)
        val login = LoginUseCase(authRepository)

        observarSessao().test {
            assertNull(awaitItem())

            login(usuario = "tecnico.demo", senha = "campo123")

            assertEquals("tec-1", (awaitItem() as Tecnico).id)
        }
    }

    @Test
    fun `logout limpa a sessao`() = runTest {
        val authRepository = FakeAuthRepository()
        val observarSessao = ObservarSessaoUseCase(authRepository)
        val login = LoginUseCase(authRepository)
        val logout = LogoutUseCase(authRepository)

        observarSessao().test {
            assertNull(awaitItem())
            login(usuario = "tecnico.demo", senha = "campo123")
            awaitItem()

            logout()

            assertNull(awaitItem())
        }
    }
}
