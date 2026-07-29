package com.portfolio.campomobile.domain.usecase

import com.portfolio.campomobile.domain.checksum.ChecksumGenerator
import com.portfolio.campomobile.domain.model.OrdemServico
import com.portfolio.campomobile.domain.repository.OrdemServicoRepository
import javax.inject.Inject

/**
 * Conclui uma OS em campo. Antes de persistir, gera um checksum de integridade (via
 * [ChecksumGenerator], implementado nativamente com NDK/JNI) a partir do id da OS, da
 * observação de conclusão e do instante local — permitindo detectar adulteração do registro
 * entre a conclusão offline e a sincronização (ver docs/02-arquitetura-design.md).
 */
class ConcluirOrdemServicoUseCase @Inject constructor(
    private val ordemServicoRepository: OrdemServicoRepository,
    private val checksumGenerator: ChecksumGenerator,
) {
    suspend operator fun invoke(ordemId: String, observacao: String): Result<OrdemServico> {
        if (observacao.isBlank()) {
            return Result.failure(IllegalArgumentException("A observação de conclusão é obrigatória."))
        }

        val agora = System.currentTimeMillis()
        val checksum = checksumGenerator.gerar("$ordemId|$observacao|$agora")

        return ordemServicoRepository.concluirOrdem(
            ordemId = ordemId,
            observacao = observacao.trim(),
            concluidaEmEpochMillis = agora,
            checksum = checksum,
        )
    }
}
