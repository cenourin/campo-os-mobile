package com.portfolio.campomobile.data.remote

import com.portfolio.campomobile.data.remote.dto.ConcluirOrdemRequestDto
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Verifica o contrato REST descrito em docs/02-arquitetura-design.md contra um servidor HTTP de
 * teste (sem rede real), garantindo que o parsing de JSON e as rotas continuam corretos.
 */
class OrdemServicoApiTest {

    private lateinit var server: MockWebServer
    private lateinit var api: OrdemServicoApi

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        val json = Json { ignoreUnknownKeys = true }
        val retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        api = retrofit.create(OrdemServicoApi::class.java)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `lista ordens desserializando a resposta JSON`() = runTest {
        server.enqueue(
            MockResponse().setBody(
                """
                [
                  {
                    "id": "os-1001",
                    "cliente": {"id": "cli-1", "nome": "Padaria Bom Trigo", "endereco": "Av. Central, 450", "telefone": "62999990000"},
                    "itens": [{"id": "item-1", "descricao": "Manutenção de forno", "quantidade": 1}],
                    "status": "ABERTA",
                    "criadaEmEpochMillis": 1752000000000
                  }
                ]
                """.trimIndent(),
            ),
        )

        val ordens = api.listarOrdens("tec-demo-1")

        assertEquals(1, ordens.size)
        assertEquals("os-1001", ordens.first().id)
        assertEquals("Padaria Bom Trigo", ordens.first().cliente.nome)
        assertEquals("/api/v1/tecnicos/tec-demo-1/ordens", server.takeRequest().path)
    }

    @Test
    fun `conclui ordem enviando o corpo esperado`() = runTest {
        server.enqueue(
            MockResponse().setBody(
                """
                {
                  "id": "os-1003",
                  "cliente": {"id": "cli-3", "nome": "Farmácia Vida Nova", "endereco": "Av. Norte, 88", "telefone": "62999991000"},
                  "itens": [],
                  "status": "CONCLUIDA",
                  "criadaEmEpochMillis": 1751900000000,
                  "concluidaEmEpochMillis": 1752100000000,
                  "observacaoConclusao": "Instalação concluída",
                  "checksumConclusao": "deadbeefcafef00d"
                }
                """.trimIndent(),
            ),
        )

        val atualizada = api.concluirOrdem(
            "os-1003",
            ConcluirOrdemRequestDto(
                observacao = "Instalação concluída",
                concluidaEmEpochMillis = 1_752_100_000_000L,
                checksum = "deadbeefcafef00d",
            ),
        )

        val requisicao = server.takeRequest()
        assertEquals("PATCH", requisicao.method)
        assertEquals("/api/v1/ordens/os-1003/concluir", requisicao.path)
        assertEquals("deadbeefcafef00d", atualizada.checksumConclusao)
    }
}
