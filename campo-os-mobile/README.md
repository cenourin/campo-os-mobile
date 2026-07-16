# Campo OS — Painel Android do Técnico de Campo

Aplicativo Android (Kotlin, Jetpack Compose, MVVM + Clean Architecture) para técnicos de
campo consultarem e atualizarem, com suporte offline, as ordens de serviço (OS) atribuídas a
eles. Projeto de portfólio pessoal, desenhado para o perfil técnico de vagas de **Estágio em
Desenvolvimento Android**.

## Destaques técnicos

- **Multi-módulo (Clean Architecture)**: `domain` (Kotlin puro, sem Android) → `data`
  (Retrofit + Room + DataStore) → `app` (Compose, Hilt, WorkManager).
- **Offline-first**: toda leitura e ação (iniciar/concluir OS) funciona a partir do cache
  local (Room); mudanças feitas offline entram numa fila e são sincronizadas depois.
- **Sincronização em segundo plano**: `WorkManager` reenvia pendências periodicamente (com
  retentativa exponencial) e sob demanda.
- **Modo demonstração**: por padrão (`BuildConfig.DEMO_MODE = true`), o app usa um data
  source fake em memória — **não precisa de nenhum backend rodando** para ser avaliado.
- **Android NDK/JNI**: o checksum de integridade de cada conclusão de OS é calculado em C++
  nativo (`app/src/main/cpp/integrity_checker.cpp`), exposto via JNI.
- **Gradle version catalogs** e plugin de compilador do Compose desacoplado do Kotlin —
  padrões mais recentes de projeto do Android Studio.

## Como rodar

Pré-requisito: **Android Studio** (Ladybug/Koala ou mais recente), com SDK 35 e NDK
27.2.12479018 instalados (o Android Studio oferece para instalar automaticamente ao abrir o
projeto, caso faltem).

1. Abra a pasta `campo-os-mobile/` no Android Studio ("Open" → selecionar esta pasta).
2. Aguarde a sincronização do Gradle.
   > O binário `gradle/wrapper/gradle-wrapper.jar` não é versionado neste repositório (é um
   > artefato binário). Se o Android Studio reclamar do wrapper ausente/incompleto ao abrir,
   > use **File → Sync Project with Gradle Files** com "Use Gradle from: descoberto
   > automaticamente" ou execute `gradle wrapper --gradle-version 8.9` uma vez, caso tenha o
   > Gradle instalado localmente — o Android Studio também oferece para regenerá-lo
   > automaticamente na primeira sincronização.
3. Rode a configuração `app` num emulador ou dispositivo (▶ no Android Studio).
4. Na tela de login, toque em **"Preencher credenciais de demonstração"** (usuário
   `tecnico.demo`, senha `campo123`) e entre — nenhuma configuração adicional é necessária.

## Testes

```bash
# Domínio, dados e ViewModels (JVM puro, sem emulador)
./gradlew :domain:test :data:testDebugUnitTest :app:testDebugUnitTest

# Teste instrumentado de Compose (exige dispositivo/emulador conectado)
./gradlew :app:connectedDebugAndroidTest
```

39 testes automatizados no total (17 domínio, 12 dados, 8 ViewModel, 2 instrumentados) — ver
`docs/03-plano-de-testes.md` para o detalhamento por caso de teste.

## Engenharia de software

A pasta [`docs/`](docs) documenta:

1. [`01-requisitos.md`](docs/01-requisitos.md) — escopo, atores, requisitos funcionais/não
   funcionais, casos de uso e critérios de aceite.
2. [`02-arquitetura-design.md`](docs/02-arquitetura-design.md) — módulos, decisões de
   arquitetura (modo demo e checksum nativo, com contexto/decisão/consequência), contrato
   REST e modelo de dados.
3. [`03-plano-de-testes.md`](docs/03-plano-de-testes.md) — casos de teste por módulo e
   definition of done.
4. [`relatorio-tecnico.pdf`](docs/relatorio-tecnico.pdf) — relatório técnico consolidado
   (fonte em [`relatorio-tecnico.tex`](docs/relatorio-tecnico.tex)).

## Estrutura do projeto

```
campo-os-mobile/
├── domain/   # Kotlin puro: modelos, portas (interfaces de repositório) e casos de uso
├── data/     # Retrofit, Room, DataStore e o data source fake do modo demo
├── app/      # UI Compose (MVVM), navegação, DI (Hilt), WorkManager e o módulo nativo (NDK)
└── docs/     # Documentação de engenharia de software
```
