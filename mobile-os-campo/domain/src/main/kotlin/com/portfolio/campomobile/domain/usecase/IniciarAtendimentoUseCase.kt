package com.portfolio.campomobile.domain.usecase

import com.portfolio.campomobile.domain.model.OrdemServico
import com.portfolio.campomobile.domain.repository.OrdemServicoRepository
import javax.inject.Inject

class IniciarAtendimentoUseCase @Inject constructor(
    private val ordemServicoRepository: OrdemServicoRepository,
) {
    suspend operator fun invoke(ordemId: String): Result<OrdemServico> =
        ordemServicoRepository.iniciarAtendimento(ordemId)
}
