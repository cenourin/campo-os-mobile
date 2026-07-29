package com.portfolio.campomobile.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portfolio.campomobile.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun aoMudarUsuario(valor: String) {
        _uiState.update { it.copy(usuario = valor, erro = null) }
    }

    fun aoMudarSenha(valor: String) {
        _uiState.update { it.copy(senha = valor, erro = null) }
    }

    fun entrar() {
        val estadoAtual = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(carregando = true, erro = null) }
            val resultado = loginUseCase(estadoAtual.usuario, estadoAtual.senha)
            _uiState.update {
                it.copy(
                    carregando = false,
                    loginRealizadoComSucesso = resultado.isSuccess,
                    erro = resultado.exceptionOrNull()?.message,
                )
            }
        }
    }
}
