package com.portfolio.campomobile.data.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.portfolio.campomobile.domain.model.Tecnico
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessaoDataStore by preferencesDataStore(name = "sessao_tecnico")

/** Persiste a sessão do técnico autenticado localmente (sem exigir login a cada abertura do app). */
@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Chaves {
        val TECNICO_ID = stringPreferencesKey("tecnico_id")
        val NOME = stringPreferencesKey("nome")
        val TOKEN = stringPreferencesKey("token")
    }

    fun observarTecnico(): Flow<Tecnico?> = context.sessaoDataStore.data.map { preferencias ->
        val id = preferencias[Chaves.TECNICO_ID] ?: return@map null
        val nome = preferencias[Chaves.NOME] ?: return@map null
        val token = preferencias[Chaves.TOKEN] ?: return@map null
        Tecnico(id = id, nome = nome, token = token)
    }

    suspend fun salvar(tecnico: Tecnico) {
        context.sessaoDataStore.edit { preferencias ->
            preferencias[Chaves.TECNICO_ID] = tecnico.id
            preferencias[Chaves.NOME] = tecnico.nome
            preferencias[Chaves.TOKEN] = tecnico.token
        }
    }

    suspend fun limpar() {
        context.sessaoDataStore.edit { it.clear() }
    }
}
