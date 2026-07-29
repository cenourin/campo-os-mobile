package com.portfolio.campomobile.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portfolio.campomobile.domain.model.Tecnico
import com.portfolio.campomobile.domain.usecase.ObservarSessaoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

sealed interface SessaoEstado {
    data object Carregando : SessaoEstado
    data class Definida(val tecnico: Tecnico?) : SessaoEstado
}

/** Decide, uma única vez por processo, se o app abre na tela de login ou na lista de OS. */
@HiltViewModel
class AppViewModel @Inject constructor(
    observarSessao: ObservarSessaoUseCase,
) : ViewModel() {

    private val _sessao = MutableStateFlow<SessaoEstado>(SessaoEstado.Carregando)
    val sessao: StateFlow<SessaoEstado> = _sessao.asStateFlow()

    init {
        observarSessao()
            .onEach { tecnico -> _sessao.value = SessaoEstado.Definida(tecnico) }
            .launchIn(viewModelScope)
    }
}
