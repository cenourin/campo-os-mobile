package com.portfolio.campoos.domain.usecase

import com.portfolio.campoos.domain.repository.OrdemServicoRepository
import javax.inject.Inject

class SincronizarPendenciasUseCase @Inject constructor(
    private val ordemServicoRepository: OrdemServicoRepository,
) {
    suspend operator fun invoke(): Result<Int> = ordemServicoRepository.sincronizarPendencias()
}
