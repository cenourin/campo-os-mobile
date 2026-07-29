package com.portfolio.campomobile.sync

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncScheduler @Inject constructor(
    private val workManager: WorkManager,
) {
    fun agendarSincronizacaoPeriodica() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()

        workManager.enqueueUniquePeriodicWork(
            NOME_TRABALHO_PERIODICO,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    /** Disparo imediato (ex.: botão "Sincronizar agora" na lista de OS), sem esperar a janela periódica. */
    fun sincronizarAgora() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .build()

        workManager.enqueueUniqueWork(NOME_TRABALHO_IMEDIATO, ExistingWorkPolicy.REPLACE, request)
    }

    private companion object {
        const val NOME_TRABALHO_PERIODICO = "sincronizacao-periodica"
        const val NOME_TRABALHO_IMEDIATO = "sincronizacao-imediata"
    }
}
