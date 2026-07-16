package com.portfolio.campoos.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.portfolio.campoos.data.local.dao.OrdemServicoDao
import com.portfolio.campoos.data.local.entity.OrdemServicoEntity

@Database(entities = [OrdemServicoEntity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class CampoOsDatabase : RoomDatabase() {
    abstract fun ordemServicoDao(): OrdemServicoDao

    companion object {
        const val NOME_ARQUIVO = "campo-os.db"
    }
}
