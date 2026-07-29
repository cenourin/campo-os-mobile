package com.portfolio.campomobile.data.local.db

import androidx.room.TypeConverter
import com.portfolio.campomobile.data.local.entity.ItemOrdemServicoLocal
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {

    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromItensJson(valor: String): List<ItemOrdemServicoLocal> =
        json.decodeFromString(valor)

    @TypeConverter
    fun itensToJson(itens: List<ItemOrdemServicoLocal>): String =
        json.encodeToString(itens)
}
