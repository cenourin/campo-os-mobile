package com.portfolio.campomobile.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.portfolio.campomobile.domain.usecase.SincronizarPendenciasUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Reenvia ao backend, em segundo plano, as mudanças de status feitas offline (início/conclusão
 * de OS). Agendado periodicamente por [SyncScheduler] com uma constraint de rede conectada;
 * também pode ser disparado sob demanda pela UI (ver OrdensListViewModel).
 */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val sincronizarPendencias: SincronizarPendenciasUseCase,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val resultado = sincronizarPendencias()
        return if (resultado.isSuccess) Result.success() else Result.retry()
    }
}
