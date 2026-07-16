package com.portfolio.campoos.integrity

import com.portfolio.campoos.domain.checksum.ChecksumGenerator
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Adaptador (Clean Architecture) da porta [ChecksumGenerator] do domínio, implementado em
 * código nativo via JNI/NDK — ver `app/src/main/cpp/integrity_checker.cpp`. O domínio nunca
 * referencia JNI diretamente; apenas o binding do Hilt (ver `di/ChecksumModule.kt`) conecta as
 * duas pontas.
 */
@Singleton
class IntegrityChecker @Inject constructor() : ChecksumGenerator {

    override fun gerar(entrada: String): String = nativeGerarChecksum(entrada)

    private external fun nativeGerarChecksum(entrada: String): String

    companion object {
        init {
            System.loadLibrary("integritychecker")
        }
    }
}
