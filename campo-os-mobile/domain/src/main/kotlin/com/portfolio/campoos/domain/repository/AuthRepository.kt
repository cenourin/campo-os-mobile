package com.portfolio.campoos.domain.repository

import com.portfolio.campoos.domain.model.Tecnico
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observarSessao(): Flow<Tecnico?>
    suspend fun login(usuario: String, senha: String): Result<Tecnico>
    suspend fun logout()
}
