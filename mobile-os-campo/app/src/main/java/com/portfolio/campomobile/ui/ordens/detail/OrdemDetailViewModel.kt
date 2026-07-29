package com.portfolio.campomobile.ui.ordens.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portfolio.campomobile.domain.usecase.ConcluirOrdemServicoUseCase
import com.portfolio.campomobile.domain.usecase.IniciarAtendimentoUseCase
import com.portfolio.campomobile.domain.usecase.ObservarOrdensDoTecnicoUseCase
import com.portfolio.campomobile.domain.usecase.ObservarSessaoUseCase
import com.portfolio.campomobile.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrdemDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observarSessao: ObservarSessaoUseCase,
    observarOrdensDoTecnico: ObservarOrdensDoTecnicoUseCase,
    private val iniciarAtendimentoUseCase: IniciarAtendimentoUseCase,
    private val concluirOrdemServicoUseCase: ConcluirOrdemServicoUseCase,
) : ViewModel() {

    private val ordemId: String = checkNotNull(savedStateHandle[Routes.OrdemDetail.ARG_ORDEM_ID])

    private val _uiState = MutableStateFlow(OrdemDetailUiState())
    val uiState: StateFlow<OrdemDetailUiState> = _uiState.asStateFlow()

    init {
        observarSessao()
            .filterNotNull()
            .flatMapLatest { tecnico -> observarOrdensDoTecnico(tecnico.id) }
            .map { ordens -> ordens.firstOrNull { it.id == ordemId } }
            .onEach { ordem -> _uiState.value = _uiState.value.copy(ordem = ordem) }
            .launchIn(viewModelScope)
    }

    fun aoMudarObservacao(valor: String) {
        _uiState.value = _uiState.value.copy(observacaoDigitada = valor, erro = null)
    }

    fun iniciarAtendimento() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(carregandoAcao = true, erro = null)
            val resultado = iniciarAtendimentoUseCase(ordemId)
            _uiState.value = _uiState.value.copy(
                carregandoAcao = false,
                erro = resultado.exceptionOrNull()?.message,
            )
        }
    }

    fun concluirOrdem() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(carregandoAcao = true, erro = null)
            val resultado = concluirOrdemServicoUseCase(ordemId, _uiState.value.observacaoDigitada)
            _uiState.value = _uiState.value.copy(
                carregandoAcao = false,
                erro = resultado.exceptionOrNull()?.message,
            )
        }
    }
}
