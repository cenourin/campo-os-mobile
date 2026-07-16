package com.portfolio.campoos.domain.usecase

import com.portfolio.campoos.domain.model.OrdemServico
import com.portfolio.campoos.domain.repository.OrdemServicoRepository
import javax.inject.Inject

class IniciarAtendimentoUseCase @Inject constructor(
    private val ordemServicoRepository: OrdemServicoRepository,
) {
    suspend operator fun invoke(ordemId: String): Result<OrdemServico> =
        ordemServicoRepository.iniciarAtendimento(ordemId)
}
