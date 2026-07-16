package com.portfolio.campoos.domain.usecase

import com.portfolio.campoos.domain.model.OrdemServico
import com.portfolio.campoos.domain.repository.OrdemServicoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservarOrdensDoTecnicoUseCase @Inject constructor(
    private val ordemServicoRepository: OrdemServicoRepository,
) {
    operator fun invoke(tecnicoId: String): Flow<List<OrdemServico>> =
        ordemServicoRepository.observarOrdensDoTecnico(tecnicoId)
}
