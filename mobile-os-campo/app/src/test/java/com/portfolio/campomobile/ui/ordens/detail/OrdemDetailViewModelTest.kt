package com.portfolio.campomobile.ui.ordens.detail

import androidx.lifecycle.SavedStateHandle
import com.portfolio.campomobile.domain.model.Cliente
import com.portfolio.campomobile.domain.model.OrdemServico
import com.portfolio.campomobile.domain.model.StatusOS
import com.portfolio.campomobile.domain.model.Tecnico
import com.portfolio.campomobile.domain.usecase.ConcluirOrdemServicoUseCase
import com.portfolio.campomobile.domain.usecase.IniciarAtendimentoUseCase
import com.portfolio.campomobile.domain.usecase.ObservarOrdensDoTecnicoUseCase
import com.portfolio.campomobile.domain.usecase.ObservarSessaoUseCase
import com.portfolio.campomobile.navigation.Routes
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

private val TECNICO_TESTE = Tecnico(id = "tec-1", nome = "Técnico Teste", token = "token")

private fun ordemDeTeste(status: StatusOS) = OrdemServico(
    id = "os-1",
    cliente = Cliente("cli-1", "Cliente Teste", "Endereço Teste", "62999990000"),
    itens = emptyList(),
    status = status,
    criadaEmEpochMillis = 0L,
)

@OptIn(ExperimentalCoroutinesApi::class)
class OrdemDetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private lateinit var sessaoFlow: MutableStateFlow<Tecnico?>
    private lateinit var ordensFlow: MutableStateFlow<List<OrdemServico>>
    private lateinit var iniciarAtendimentoUseCase: IniciarAtendimentoUseCase
    private lateinit var concluirOrdemServicoUseCase: ConcluirOrdemServicoUseCase

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        sessaoFlow = MutableStateFlow(TECNICO_TESTE)
        ordensFlow = MutableStateFlow(listOf(ordemDeTeste(StatusOS.ABERTA)))
        iniciarAtendimentoUseCase = mockk()
        concluirOrdemServicoUseCase = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun criarViewModel(): OrdemDetailViewModel {
        val observarSessao: ObservarSessaoUseCase = mockk { every { this@mockk() } returns sessaoFlow }
        val observarOrdensDoTecnico: ObservarOrdensDoTecnicoUseCase = mockk { every { this@mockk(any()) } returns ordensFlow }
        val savedStateHandle = SavedStateHandle(mapOf(Routes.OrdemDetail.ARG_ORDEM_ID to "os-1"))
        return OrdemDetailViewModel(
            savedStateHandle,
            observarSessao,
            observarOrdensDoTecnico,
            iniciarAtendimentoUseCase,
            concluirOrdemServicoUseCase,
        )
    }

    @Test
    fun `carrega a OS correspondente ao id da rota`() = runTest {
        val viewModel = criarViewModel()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals("os-1", viewModel.uiState.value.ordem?.id)
    }

    @Test
    fun `iniciar atendimento com sucesso nao deixa erro no estado`() = runTest {
        coEvery { iniciarAtendimentoUseCase("os-1") } returns Result.success(ordemDeTeste(StatusOS.EM_ANDAMENTO))
        val viewModel = criarViewModel()
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.iniciarAtendimento()
        dispatcher.scheduler.advanceUntilIdle()

        assertNull(viewModel.uiState.value.erro)
    }

    @Test
    fun `concluir ordem com falha exibe a mensagem de erro`() = runTest {
        coEvery { concluirOrdemServicoUseCase("os-1", "Serviço finalizado.") } returns
            Result.failure(IllegalStateException("Não é possível concluir a partir do status ABERTA."))
        val viewModel = criarViewModel()
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.aoMudarObservacao("Serviço finalizado.")
        viewModel.concluirOrdem()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals("Não é possível concluir a partir do status ABERTA.", viewModel.uiState.value.erro)
    }
}
