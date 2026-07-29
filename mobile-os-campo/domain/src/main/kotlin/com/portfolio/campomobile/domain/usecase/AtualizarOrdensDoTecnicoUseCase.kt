package com.portfolio.campomobile.domain.usecase

import com.portfolio.campomobile.domain.repository.OrdemServicoRepository
import javax.inject.Inject

class AtualizarOrdensDoTecnicoUseCase @Inject constructor(
    private val ordemServicoRepository: OrdemServicoRepository,
) {
    suspend operator fun invoke(tecnicoId: String): Result<Unit> =
        ordemServicoRepository.atualizarOrdensDoTecnico(tecnicoId)
}
