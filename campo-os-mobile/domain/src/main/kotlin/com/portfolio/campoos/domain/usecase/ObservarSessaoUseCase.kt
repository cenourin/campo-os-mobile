package com.portfolio.campoos.domain.usecase

import com.portfolio.campoos.domain.model.Tecnico
import com.portfolio.campoos.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservarSessaoUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    operator fun invoke(): Flow<Tecnico?> = authRepository.observarSessao()
}
