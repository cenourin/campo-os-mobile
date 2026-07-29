package com.portfolio.campomobile.ui.login

import com.portfolio.campomobile.domain.model.Tecnico
import com.portfolio.campomobile.domain.usecase.LoginUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var loginUseCase: LoginUseCase
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        loginUseCase = mockk()
        viewModel = LoginViewModel(loginUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `entrar com sucesso atualiza o estado para login realizado`() = runTest {
        coEvery { loginUseCase("tecnico.demo", "campo123") } returns
            Result.success(Tecnico("tec-1", "Técnico Demo", "token"))

        viewModel.aoMudarUsuario("tecnico.demo")
        viewModel.aoMudarSenha("campo123")
        viewModel.entrar()
        dispatcher.scheduler.advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertTrue(estado.loginRealizadoComSucesso)
        assertFalse(estado.carregando)
        assertNull(estado.erro)
    }

    @Test
    fun `entrar com falha mantem a tela de login e mostra o erro`() = runTest {
        coEvery { loginUseCase(any(), any()) } returns Result.failure(IllegalArgumentException("Usuário ou senha inválidos."))

        viewModel.aoMudarUsuario("tecnico.demo")
        viewModel.aoMudarSenha("errada")
        viewModel.entrar()
        dispatcher.scheduler.advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertFalse(estado.loginRealizadoComSucesso)
        assertEquals("Usuário ou senha inválidos.", estado.erro)
    }
}
