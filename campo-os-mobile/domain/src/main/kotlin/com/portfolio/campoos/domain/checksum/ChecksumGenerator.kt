package com.portfolio.campoos.domain.checksum

/**
 * Porta de domínio para geração do checksum de integridade de uma conclusão de OS.
 *
 * A implementação real (adaptador) roda em código nativo via JNI/NDK — ver
 * `app/src/main/cpp/integrity_checker.cpp` e `IntegrityChecker` no módulo `app`.
 * O domínio não sabe nem precisa saber disso: depende apenas desta interface,
 * o que também permite substituí-la por uma implementação em Kotlin puro nos testes.
 */
fun interface ChecksumGenerator {
    fun gerar(entrada: String): String
}
