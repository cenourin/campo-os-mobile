package com.portfolio.campomobile.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class OrdemServicoDto(
    val id: String,
    val cliente: ClienteDto,
    val itens: List<ItemOrdemServicoDto>,
    val status: String,
    val criadaEmEpochMillis: Long,
    val concluidaEmEpochMillis: Long? = null,
    val observacaoConclusao: String? = null,
    val checksumConclusao: String? = null,
)

@Serializable
data class ConcluirOrdemRequestDto(
    val observacao: String,
    val concluidaEmEpochMillis: Long,
    val checksum: String,
)

@Serializable
data class LoginRequestDto(
    val usuario: String,
    val senha: String,
)

@Serializable
data class LoginResponseDto(
    val tecnicoId: String,
    val nome: String,
    val token: String,
)
