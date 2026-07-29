package com.portfolio.campomobile.ui.ordens.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portfolio.campomobile.domain.model.Tecnico
import com.portfolio.campomobile.domain.usecase.AtualizarOrdensDoTecnicoUseCase
import com.portfolio.campomobile.domain.usecase.LogoutUseCase
import com.portfolio.campomobile.domain.usecase.ObservarOrdensDoTecnicoUseCase
import com.portfolio.campomobile.domain.usecase.ObservarQuantidadePendenteUseCase
import com.portfolio.campomobile.domain.usecase.ObservarSessaoUseCase
import com.portfolio.campomobile.sync.SyncScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrdensListViewModel @Inject constructor(
    observarSessao: ObservarSessaoUseCase,
    private val observarOrdensDoTecnico: ObservarOrdensDoTecnicoUseCase,
    private val observarQuantidadePendente: ObservarQuantidadePendenteUseCase,
    private val atualizarOrdensDoTecnico: AtualizarOrdensDoTecnicoUseCase,
    private val logout: LogoutUseCase,
    private val syncScheduler: SyncScheduler,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrdensListUiState())
    val uiState: StateFlow<OrdensListUiState> = _uiState.asStateFlow()

    private var tecnicoAtual: Tecnico? = null

    init {
        observarSessao()
            .filterNotNull()
            .onEach { tecnico ->
                val eraOutroTecnico = tecnicoAtual?.id != tecnico.id
                tecnicoAtual = tecnico
                // Ao detectar uma sessão (login ou app recém-aberto), busca o backend uma vez;
                // o resultado chega à UI via Room, sem acoplar esta atualização à combine abaixo.
                if (eraOutroTecnico) viewModelScope.launch { atualizarOrdensDoTecnico(tecnico.id) }
            }
            .flatMapLatest { tecnico ->
                combine(
                    observarOrdensDoTecnico(tecnico.id),
                    observarQuantidadePendente(),
                ) { ordens, quantidadePendente ->
                    OrdensListUiState(nomeTecnico = tecnico.nome, ordens = ordens, quantidadePendente = quantidadePendente)
                }
            }
            .onEach { estado -> _uiState.value = estado.copy(atualizando = _uiState.value.atualizando, erro = _uiState.value.erro) }
            .launchIn(viewModelScope)
    }

    fun atualizar() {
        val tecnico = tecnicoAtual ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(atualizando = true, erro = null)
            val resultado = atualizarOrdensDoTecnico(tecnico.id)
            _uiState.value = _uiState.value.copy(atualizando = false, erro = resultado.exceptionOrNull()?.message)
        }
    }

    fun sincronizarAgora() {
        syncScheduler.sincronizarAgora()
    }

    fun sair() {
        viewModelScope.launch { logout() }
    }
}
