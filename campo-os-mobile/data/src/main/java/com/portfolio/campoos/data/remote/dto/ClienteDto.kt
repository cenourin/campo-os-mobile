package com.portfolio.campoos.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ClienteDto(
    val id: String,
    val nome: String,
    val endereco: String,
    val telefone: String,
)
