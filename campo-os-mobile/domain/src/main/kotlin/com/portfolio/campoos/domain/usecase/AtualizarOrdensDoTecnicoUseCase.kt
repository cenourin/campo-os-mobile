package com.portfolio.campoos.domain.usecase

import com.portfolio.campoos.domain.repository.OrdemServicoRepository
import javax.inject.Inject

class AtualizarOrdensDoTecnicoUseCase @Inject constructor(
    private val ordemServicoRepository: OrdemServicoRepository,
) {
    suspend operator fun invoke(tecnicoId: String): Result<Unit> =
        ordemServicoRepository.atualizarOrdensDoTecnico(tecnicoId)
}
