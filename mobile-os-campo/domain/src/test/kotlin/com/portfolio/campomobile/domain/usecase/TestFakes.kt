package com.portfolio.campomobile.domain.usecase

import com.portfolio.campomobile.domain.checksum.ChecksumGenerator
import com.portfolio.campomobile.domain.model.Cliente
import com.portfolio.campomobile.domain.model.OrdemServico
import com.portfolio.campomobile.domain.model.StatusOS
import com.portfolio.campomobile.domain.model.Tecnico
import com.portfolio.campomobile.domain.repository.AuthRepository
import com.portfolio.campomobile.domain.repository.OrdemServicoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

fun ordemServicoDeTeste(
    id: String = "os-1",
    status: StatusOS = StatusOS.ABERTA,
) = OrdemServico(
    id = id,
    cliente = Cliente(id = "cliente-1", nome = "Cliente Teste", endereco = "Rua Teste, 100", telefone = "62999990000"),
    itens = emptyList(),
    status = status,
    criadaEmEpochMillis = 0L,
)

class FakeAuthRepository : AuthRepository {
    var proximoResultadoLogin: Result<Tecnico> = Result.success(Tecnico(id = "tec-1", nome = "Técnico Teste", token = "token"))
    private val sessao = MutableStateFlow<Tecnico?>(null)
    var chamadasLogin = 0

    override fun observarSessao(): Flow<Tecnico?> = sessao.asStateFlow()

    override suspend fun login(usuario: String, senha: String): Result<Tecnico> {
        chamadasLogin++
        proximoResultadoLogin.onSuccess { sessao.value = it }
        return proximoResultadoLogin
    }

    override suspend fun logout() {
        sessao.value = null
    }
}

class FakeOrdemServicoRepository : OrdemServicoRepository {
    val ordens = MutableStateFlow<List<OrdemServico>>(listOf(ordemServicoDeTeste()))
    val quantidadePendente = MutableStateFlow(0)
    var proximoResultadoSincronizacao: Result<Int> = Result.success(0)
    var ultimoChecksumRecebido: String? = null
    var ultimaObservacaoRecebida: String? = null

    override fun observarOrdensDoTecnico(tecnicoId: String): Flow<List<OrdemServico>> = ordens

    override fun observarQuantidadePendente(): Flow<Int> = quantidadePendente

    override suspend fun atualizarOrdensDoTecnico(tecnicoId: String): Result<Unit> = Result.success(Unit)

    override suspend fun iniciarAtendimento(ordemId: String): Result<OrdemServico> {
        val atual = ordens.value.first { it.id == ordemId }
        if (!atual.status.podeTransicionarPara(StatusOS.EM_ANDAMENTO)) {
            return Result.failure(IllegalStateException("Transição inválida"))
        }
        val atualizada = atual.copy(status = StatusOS.EM_ANDAMENTO, pendenteSincronizacao = true)
        ordens.value = ordens.value.map { if (it.id == ordemId) atualizada else it }
        return Result.success(atualizada)
    }

    override suspend fun concluirOrdem(
        ordemId: String,
        observacao: String,
        concluidaEmEpochMillis: Long,
        checksum: String,
    ): Result<OrdemServico> {
        ultimoChecksumRecebido = checksum
        ultimaObservacaoRecebida = observacao
        val atual = ordens.value.first { it.id == ordemId }
        val atualizada = atual.copy(
            status = StatusOS.CONCLUIDA,
            observacaoConclusao = observacao,
            concluidaEmEpochMillis = concluidaEmEpochMillis,
            checksumConclusao = checksum,
            pendenteSincronizacao = true,
        )
        ordens.value = ordens.value.map { if (it.id == ordemId) atualizada else it }
        return Result.success(atualizada)
    }

    override suspend fun sincronizarPendencias(): Result<Int> = proximoResultadoSincronizacao
}

class FakeChecksumGenerator(private val valorFixo: String = "checksum-fake") : ChecksumGenerator {
    var ultimaEntrada: String? = null
    override fun gerar(entrada: String): String {
        ultimaEntrada = entrada
        return valorFixo
    }
}
