package com.portfolio.campomobile.domain.repository

import com.portfolio.campomobile.domain.model.Tecnico
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observarSessao(): Flow<Tecnico?>
    suspend fun login(usuario: String, senha: String): Result<Tecnico>
    suspend fun logout()
}
