package com.portfolio.campomobile.domain.usecase

import com.portfolio.campomobile.domain.model.Tecnico
import com.portfolio.campomobile.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(usuario: String, senha: String): Result<Tecnico> {
        if (usuario.isBlank() || senha.isBlank()) {
            return Result.failure(IllegalArgumentException("Usuário e senha são obrigatórios."))
        }
        return authRepository.login(usuario.trim(), senha)
    }
}
