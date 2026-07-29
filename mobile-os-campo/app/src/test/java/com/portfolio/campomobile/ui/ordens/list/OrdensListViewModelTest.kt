package com.portfolio.campomobile.ui.ordens.list

import com.portfolio.campomobile.domain.model.Cliente
import com.portfolio.campomobile.domain.model.OrdemServico
import com.portfolio.campomobile.domain.model.StatusOS
import com.portfolio.campomobile.domain.model.Tecnico
import com.portfolio.campomobile.domain.usecase.AtualizarOrdensDoTecnicoUseCase
import com.portfolio.campomobile.domain.usecase.LogoutUseCase
import com.portfolio.campomobile.domain.usecase.ObservarOrdensDoTecnicoUseCase
import com.portfolio.campomobile.domain.usecase.ObservarQuantidadePendenteUseCase
import com.portfolio.campomobile.domain.usecase.ObservarSessaoUseCase
import com.portfolio.campomobile.sync.SyncScheduler
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

private val TECNICO_TESTE = Tecnico(id = "tec-1", nome = "Técnico Teste", token = "token")

private fun ordemDeTeste(id: String) = OrdemServico(
    id = id,
    cliente = Cliente("cli-1", "Cliente Teste", "Endereço Teste", "62999990000"),
    itens = emptyList(),
    status = StatusOS.ABERTA,
    criadaEmEpochMillis = 0L,
)

@OptIn(ExperimentalCoroutinesApi::class)
class OrdensListViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private lateinit var sessaoFlow: MutableStateFlow<Tecnico?>
    private lateinit var ordensFlow: MutableStateFlow<List<OrdemServico>>
    private lateinit var pendenteFlow: MutableStateFlow<Int>

    private lateinit var observarSessao: ObservarSessaoUseCase
    private lateinit var observarOrdensDoTecnico: ObservarOrdensDoTecnicoUseCase
    private lateinit var observarQuantidadePendente: ObservarQuantidadePendenteUseCase
    private lateinit var atualizarOrdensDoTecnico: AtualizarOrdensDoTecnicoUseCase
    private lateinit var logout: LogoutUseCase
    private lateinit var syncScheduler: SyncScheduler

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)

        sessaoFlow = MutableStateFlow(null)
        ordensFlow = MutableStateFlow(emptyList())
        pendenteFlow = MutableStateFlow(0)

        observarSessao = mockk { every { this@mockk() } returns sessaoFlow }
        observarOrdensDoTecnico = mockk { every { this@mockk(any()) } returns ordensFlow }
        observarQuantidadePendente = mockk { every { this@mockk() } returns pendenteFlow }
        atualizarOrdensDoTecnico = mockk { coEvery { this@mockk(any()) } returns Result.success(Unit) }
        logout = mockk { coEvery { this@mockk() } returns Unit }
        syncScheduler = mockk(relaxed = true)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun criarViewModel() = OrdensListViewModel(
        observarSessao,
        observarOrdensDoTecnico,
        observarQuantidadePendente,
        atualizarOrdensDoTecnico,
        logout,
        syncScheduler,
    )

    @Test
    fun `ao surgir uma sessao, busca as OS remotas e reflete nome e lista`() = runTest {
        val viewModel = criarViewModel()
        dispatcher.scheduler.advanceUntilIdle()

        sessaoFlow.value = TECNICO_TESTE
        ordensFlow.value = listOf(ordemDeTeste("os-1"), ordemDeTeste("os-2"))
        pendenteFlow.value = 1
        dispatcher.scheduler.advanceUntilIdle()

        val estado = viewModel.uiState.value
        assertEquals("Técnico Teste", estado.nomeTecnico)
        assertEquals(2, estado.ordens.size)
        assertEquals(1, estado.quantidadePendente)
        coVerify(exactly = 1) { atualizarOrdensDoTecnico("tec-1") }
    }

    @Test
    fun `sincronizarAgora aciona o agendador de trabalho`() = runTest {
        val viewModel = criarViewModel()
        sessaoFlow.value = TECNICO_TESTE
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.sincronizarAgora()

        verify(exactly = 1) { syncScheduler.sincronizarAgora() }
    }

    @Test
    fun `sair chama o caso de uso de logout`() = runTest {
        val viewModel = criarViewModel()
        sessaoFlow.value = TECNICO_TESTE
        dispatcher.scheduler.advanceUntilIdle()

        viewModel.sair()
        dispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 1) { logout() }
    }
}
