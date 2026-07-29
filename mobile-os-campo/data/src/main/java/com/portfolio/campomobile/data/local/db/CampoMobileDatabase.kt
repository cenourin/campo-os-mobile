package com.portfolio.campomobile.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.portfolio.campomobile.data.local.dao.OrdemServicoDao
import com.portfolio.campomobile.data.local.entity.OrdemServicoEntity

@Database(entities = [OrdemServicoEntity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class CampoMobileDatabase : RoomDatabase() {
    abstract fun ordemServicoDao(): OrdemServicoDao

    companion object {
        const val NOME_ARQUIVO = "campo-mobile.db"
    }
}
