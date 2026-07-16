package com.portfolio.campoos.data.repository

import com.portfolio.campoos.data.remote.AuthRemoteDataSource
import com.portfolio.campoos.data.session.SessionManager
import com.portfolio.campoos.domain.model.Tecnico
import com.portfolio.campoos.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val remoteDataSource: AuthRemoteDataSource,
    private val sessionManager: SessionManager,
) : AuthRepository {

    override fun observarSessao(): Flow<Tecnico?> = sessionManager.observarTecnico()

    override suspend fun login(usuario: String, senha: String): Result<Tecnico> = runCatching {
        val resposta = remoteDataSource.login(usuario, senha)
        val tecnico = Tecnico(id = resposta.tecnicoId, nome = resposta.nome, token = resposta.token)
        sessionManager.salvar(tecnico)
        tecnico
    }

    override suspend fun logout() {
        sessionManager.limpar()
    }
}
