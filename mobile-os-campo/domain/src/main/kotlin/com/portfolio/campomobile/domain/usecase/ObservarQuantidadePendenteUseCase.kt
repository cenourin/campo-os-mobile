package com.portfolio.campomobile.domain.usecase

import com.portfolio.campomobile.domain.repository.OrdemServicoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservarQuantidadePendenteUseCase @Inject constructor(
    private val ordemServicoRepository: OrdemServicoRepository,
) {
    operator fun invoke(): Flow<Int> = ordemServicoRepository.observarQuantidadePendente()
}
