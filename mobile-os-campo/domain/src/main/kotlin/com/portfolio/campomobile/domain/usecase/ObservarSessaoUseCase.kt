package com.portfolio.campomobile.domain.usecase

import com.portfolio.campomobile.domain.model.Tecnico
import com.portfolio.campomobile.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservarSessaoUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    operator fun invoke(): Flow<Tecnico?> = authRepository.observarSessao()
}
