package com.portfolio.campomobile.domain.usecase

import com.portfolio.campomobile.domain.repository.OrdemServicoRepository
import javax.inject.Inject

class SincronizarPendenciasUseCase @Inject constructor(
    private val ordemServicoRepository: OrdemServicoRepository,
) {
    suspend operator fun invoke(): Result<Int> = ordemServicoRepository.sincronizarPendencias()
}
