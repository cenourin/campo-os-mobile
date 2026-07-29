package com.portfolio.campomobile.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "ordens_servico")
data class OrdemServicoEntity(
    @PrimaryKey val id: String,
    val tecnicoId: String,
    val clienteId: String,
    val clienteNome: String,
    val clienteEndereco: String,
    val clienteTelefone: String,
    val itens: List<ItemOrdemServicoLocal>,
    val status: String,
    val criadaEmEpochMillis: Long,
    val concluidaEmEpochMillis: Long?,
    val observacaoConclusao: String?,
    val checksumConclusao: String?,
    val pendenteSincronizacao: Boolean,
)

@Serializable
data class ItemOrdemServicoLocal(
    val id: String,
    val descricao: String,
    val quantidade: Int,
)
