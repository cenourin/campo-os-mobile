package com.portfolio.campomobile.domain.usecase

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LoginUseCaseTest {

    private lateinit var authRepository: FakeAuthRepository
    private lateinit var useCase: LoginUseCase

    @Before
    fun setUp() {
        authRepository = FakeAuthRepository()
        useCase = LoginUseCase(authRepository)
    }

    @Test
    fun `rejeita usuario em branco sem chamar o repositorio`() = runTest {
        val resultado = useCase(usuario = "  ", senha = "1234")

        assertTrue(resultado.isFailure)
        assertEquals(0, authRepository.chamadasLogin)
    }

    @Test
    fun `rejeita senha em branco sem chamar o repositorio`() = runTest {
        val resultado = useCase(usuario = "tecnico", senha = "")

        assertTrue(resultado.isFailure)
        assertEquals(0, authRepository.chamadasLogin)
    }

    @Test
    fun `delega para o repositorio com usuario sem espacos`() = runTest {
        val resultado = useCase(usuario = "  tecnico  ", senha = "1234")

        assertTrue(resultado.isSuccess)
        assertEquals(1, authRepository.chamadasLogin)
    }

    @Test
    fun `propaga falha do repositorio`() = runTest {
        authRepository.proximoResultadoLogin = Result.failure(IllegalStateException("credenciais inválidas"))

        val resultado = useCase(usuario = "tecnico", senha = "errada")

        assertFalse(resultado.isSuccess)
    }
}
