package com.portfolio.campomobile.data.remote.fake

import com.portfolio.campomobile.data.remote.AuthRemoteDataSource
import com.portfolio.campomobile.data.remote.dto.LoginResponseDto
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Autenticação fake usada em modo demo: aceita apenas as credenciais de demonstração exibidas na
 * tela de login, para que o fluxo de erro ("credenciais inválidas") também seja demonstrável.
 */
@Singleton
class FakeAuthDataSource @Inject constructor() : AuthRemoteDataSource {

    override suspend fun login(usuario: String, senha: String): LoginResponseDto {
        delay(300L)
        if (usuario != USUARIO_DEMO || senha != SENHA_DEMO) {
            throw IllegalArgumentException("Usuário ou senha inválidos.")
        }
        return LoginResponseDto(tecnicoId = "tec-demo-1", nome = "Técnico Demonstração", token = "token-demo")
    }

    companion object {
        const val USUARIO_DEMO = "tecnico.demo"
        const val SENHA_DEMO = "campo123"
    }
}
