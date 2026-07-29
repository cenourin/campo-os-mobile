package com.portfolio.campomobile.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StatusOSTest {

    @Test
    fun `aberta pode ir para em andamento ou cancelada`() {
        assertTrue(StatusOS.ABERTA.podeTransicionarPara(StatusOS.EM_ANDAMENTO))
        assertTrue(StatusOS.ABERTA.podeTransicionarPara(StatusOS.CANCELADA))
        assertFalse(StatusOS.ABERTA.podeTransicionarPara(StatusOS.CONCLUIDA))
    }

    @Test
    fun `em andamento pode ir para concluida ou cancelada`() {
        assertTrue(StatusOS.EM_ANDAMENTO.podeTransicionarPara(StatusOS.CONCLUIDA))
        assertTrue(StatusOS.EM_ANDAMENTO.podeTransicionarPara(StatusOS.CANCELADA))
        assertFalse(StatusOS.EM_ANDAMENTO.podeTransicionarPara(StatusOS.ABERTA))
    }

    @Test
    fun `estados finais nao transicionam para nada`() {
        StatusOS.entries.filter { it == StatusOS.CONCLUIDA || it == StatusOS.CANCELADA }.forEach { estadoFinal ->
            StatusOS.entries.forEach { destino ->
                assertFalse(estadoFinal.podeTransicionarPara(destino))
            }
        }
    }
}
