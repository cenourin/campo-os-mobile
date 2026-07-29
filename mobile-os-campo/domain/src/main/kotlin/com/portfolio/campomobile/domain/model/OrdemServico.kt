package com.portfolio.campomobile.domain.model

/**
 * @property checksumConclusao gerado nativamente (ver ChecksumGenerator) no momento em que a OS
 * é concluída em campo; permite detectar, no momento da sincronização, se o registro local foi
 * adulterado entre a conclusão offline e o envio ao servidor.
 * @property pendenteSincronizacao true enquanto a mudança de status mais recente ainda não foi
 * confirmada pelo backend.
 */
data class OrdemServico(
    val id: String,
    val cliente: Cliente,
    val itens: List<ItemOrdemServico>,
    val status: StatusOS,
    val criadaEmEpochMillis: Long,
    val concluidaEmEpochMillis: Long? = null,
    val observacaoConclusao: String? = null,
    val checksumConclusao: String? = null,
    val pendenteSincronizacao: Boolean = false,
)
