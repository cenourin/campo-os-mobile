package com.portfolio.campomobile.domain.checksum

/**
 * Porta de domínio para geração do checksum de integridade de uma conclusão de OS.
 *
 * A implementação real (adaptador `IntegrityChecker`, módulo `app`) usa FNV-1a de 64 bits.
 * O domínio não sabe nem precisa saber disso: depende apenas desta interface, o que também
 * permite substituí-la por outra implementação (ou um fake) nos testes.
 */
fun interface ChecksumGenerator {
    fun gerar(entrada: String): String
}
