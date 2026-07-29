package com.portfolio.campomobile.integrity

import com.portfolio.campomobile.domain.checksum.ChecksumGenerator
import javax.inject.Inject
import javax.inject.Singleton

private const val FNV_OFFSET_BASIS = -0x340d631b7bdddcdbL
private const val FNV_PRIME = 0x100000001b3L

/**
 * Adaptador (Clean Architecture) da porta [ChecksumGenerator] do domínio.
 *
 * Implementação em Kotlin puro do FNV-1a de 64 bits (mesmo algoritmo do checksum de
 * integridade original). Determinístico e rápido, não é uma primitiva criptográfica — o
 * objetivo é detectar corrupção acidental do registro em cache local entre a conclusão
 * offline e a sincronização, não resistir a um adversário ativo.
 */
@Singleton
class IntegrityChecker @Inject constructor() : ChecksumGenerator {

    override fun gerar(entrada: String): String {
        var hash = FNV_OFFSET_BASIS
        for (byte in entrada.toByteArray(Charsets.UTF_8)) {
            hash = hash xor (byte.toLong() and 0xff)
            hash *= FNV_PRIME
        }
        return "%016x".format(hash)
    }
}
