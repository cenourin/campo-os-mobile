package com.portfolio.campoos.data.mapper

import com.portfolio.campoos.data.local.entity.ItemOrdemServicoLocal
import com.portfolio.campoos.data.local.entity.OrdemServicoEntity
import com.portfolio.campoos.data.remote.dto.OrdemServicoDto
import com.portfolio.campoos.domain.model.Cliente
import com.portfolio.campoos.domain.model.ItemOrdemServico
import com.portfolio.campoos.domain.model.OrdemServico
import com.portfolio.campoos.domain.model.StatusOS

fun OrdemServicoDto.toEntity(tecnicoId: String, pendenteSincronizacao: Boolean = false) = OrdemServicoEntity(
    id = id,
    tecnicoId = tecnicoId,
    clienteId = cliente.id,
    clienteNome = cliente.nome,
    clienteEndereco = cliente.endereco,
    clienteTelefone = cliente.telefone,
    itens = itens.map { ItemOrdemServicoLocal(it.id, it.descricao, it.quantidade) },
    status = status,
    criadaEmEpochMillis = criadaEmEpochMillis,
    concluidaEmEpochMillis = concluidaEmEpochMillis,
    observacaoConclusao = observacaoConclusao,
    checksumConclusao = checksumConclusao,
    pendenteSincronizacao = pendenteSincronizacao,
)

fun OrdemServicoEntity.toDomain() = OrdemServico(
    id = id,
    cliente = Cliente(id = clienteId, nome = clienteNome, endereco = clienteEndereco, telefone = clienteTelefone),
    itens = itens.map { ItemOrdemServico(it.id, it.descricao, it.quantidade) },
    status = StatusOS.valueOf(status),
    criadaEmEpochMillis = criadaEmEpochMillis,
    concluidaEmEpochMillis = concluidaEmEpochMillis,
    observacaoConclusao = observacaoConclusao,
    checksumConclusao = checksumConclusao,
    pendenteSincronizacao = pendenteSincronizacao,
)
