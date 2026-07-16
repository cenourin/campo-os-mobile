#include <jni.h>
#include <cstdint>
#include <cstdio>
#include <string>

// Checksum de integridade das conclusões de OS feitas offline (ver
// domain/.../checksum/ChecksumGenerator.kt e docs/02-arquitetura-design.md).
//
// Implementação: FNV-1a de 64 bits. É determinístico e extremamente rápido, o que
// importa aqui porque o cálculo roda no dispositivo do técnico a cada conclusão de OS.
// Não é uma primitiva criptográfica (não substitui HMAC/assinatura digital) — o
// objetivo é detectar corrupção/adulteração acidental do registro em cache local
// entre a conclusão offline e a sincronização, não resistir a um adversário ativo.
// Essa limitação é documentada explicitamente no relatório técnico do projeto.
namespace {

constexpr uint64_t kFnvOffsetBasis = 0xcbf29ce484222325ULL;
constexpr uint64_t kFnvPrime = 0x100000001b3ULL;

uint64_t fnv1a64(const std::string &entrada) {
    uint64_t hash = kFnvOffsetBasis;
    for (unsigned char byte : entrada) {
        hash ^= static_cast<uint64_t>(byte);
        hash *= kFnvPrime;
    }
    return hash;
}

std::string paraHex16(uint64_t valor) {
    char buffer[17];
    std::snprintf(buffer, sizeof(buffer), "%016llx", static_cast<unsigned long long>(valor));
    return std::string(buffer);
}

}  // namespace

extern "C" JNIEXPORT jstring JNICALL
Java_com_portfolio_campoos_integrity_IntegrityChecker_nativeGerarChecksum(
        JNIEnv *env,
        jobject /* this */,
        jstring entrada) {
    const char *entradaChars = env->GetStringUTFChars(entrada, nullptr);
    std::string entradaStr(entradaChars);
    env->ReleaseStringUTFChars(entrada, entradaChars);

    std::string checksum = paraHex16(fnv1a64(entradaStr));

    return env->NewStringUTF(checksum.c_str());
}
