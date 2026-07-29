package com.portfolio.campomobile.data.local.db

import com.portfolio.campomobile.data.local.entity.ItemOrdemServicoLocal
import org.junit.Assert.assertEquals
import org.junit.Test

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun `serializa e desserializa lista de itens preservando os valores`() {
        val itens = listOf(
            ItemOrdemServicoLocal(id = "item-1", descricao = "Troca de compressor", quantidade = 1),
            ItemOrdemServicoLocal(id = "item-2", descricao = "Verificação elétrica", quantidade = 2),
        )

        val json = converters.itensToJson(itens)
        val restaurados = converters.fromItensJson(json)

        assertEquals(itens, restaurados)
    }

    @Test
    fun `lista vazia vira array JSON vazio e volta vazia`() {
        val json = converters.itensToJson(emptyList())

        assertEquals(emptyList<ItemOrdemServicoLocal>(), converters.fromItensJson(json))
    }
}
