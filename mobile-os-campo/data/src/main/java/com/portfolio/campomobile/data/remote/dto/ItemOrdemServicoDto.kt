package com.portfolio.campomobile.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ItemOrdemServicoDto(
    val id: String,
    val descricao: String,
    val quantidade: Int,
)
