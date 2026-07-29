package com.portfolio.campomobile.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.portfolio.campomobile.data.local.entity.OrdemServicoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OrdemServicoDao {

    @Query("SELECT * FROM ordens_servico WHERE tecnicoId = :tecnicoId ORDER BY criadaEmEpochMillis DESC")
    fun observarPorTecnico(tecnicoId: String): Flow<List<OrdemServicoEntity>>

    @Query("SELECT COUNT(*) FROM ordens_servico WHERE pendenteSincronizacao = 1")
    fun observarQuantidadePendente(): Flow<Int>

    @Query("SELECT * FROM ordens_servico WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: String): OrdemServicoEntity?

    @Query("SELECT * FROM ordens_servico WHERE pendenteSincronizacao = 1")
    suspend fun listarPendentes(): List<OrdemServicoEntity>

    @Upsert
    suspend fun upsert(ordem: OrdemServicoEntity)

    @Upsert
    suspend fun upsertTodas(ordens: List<OrdemServicoEntity>)
}
