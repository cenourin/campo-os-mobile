# Campo Mobile — Painel Android do Técnico de Campo

Aplicativo Android (Kotlin, Jetpack Compose, MVVM + Clean Architecture) para técnicos de
campo consultarem e atualizarem, com suporte offline, as ordens de serviço (OS) atribuídas a
eles. Projeto de portfólio pessoal, desenhado para o perfil técnico de vagas de **Estágio em
Desenvolvimento Android**.

Este projeto é a reconstrução do protótipo original (`campo-os-mobile/`) sobre um toolchain
mais recente (AGP 9, Kotlin 2.2, Compose BOM 2026.02), eliminando o módulo nativo (NDK/JNI)
que, com as versões antigas de algumas dependências, disparava o aviso do Android "This app
isn't 16 KB compatible" (bibliotecas prebuilt não alinhadas a página de 16 KB). Ver
[`docs/02-arquitetura-design.md`](docs/02-arquitetura-design.md), Seção 4, para o contexto
completo dessa decisão.

## Destaques técnicos

- **Multi-módulo (Clean Architecture)**: `domain` (Kotlin puro, sem Android) → `data`
  (Retrofit + Room + DataStore) → `app` (Compose, Hilt, WorkManager).
- **Offline-first**: toda leitura e ação (iniciar/concluir OS) funciona a partir do cache
  local (Room); mudanças feitas offline entram numa fila e são sincronizadas depois.
- **Sincronização em segundo plano**: `WorkManager` reenvia pendências periodicamente (com
  retentativa exponencial) e sob demanda.
- **Modo demonstração**: por padrão (`BuildConfig.DEMO_MODE = true`), o app usa um data
  source fake em memória — **não precisa de nenhum backend rodando** para ser avaliado.
- **Checksum de integridade**: cada conclusão de OS tem um checksum FNV-1a de 64 bits
  (`IntegrityChecker`, módulo `app`) calculado em Kotlin puro.
- **Gradle version catalogs** e plugin de compilador do Compose desacoplado do Kotlin —
  padrões mais recentes de projeto do Android Studio.

## Como rodar

Pré-requisito: **Android Studio** (Narwhal ou mais recente), com SDK 37 instalado (o Android
Studio oferece para instalar automaticamente ao abrir o projeto, caso falte).

1. Abra a pasta `mobile-os-campo/` no Android Studio ("Open" → selecionar esta pasta).
2. Aguarde a sincronização do Gradle (o wrapper já está versionado no repositório, sem
   passos extras).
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

Ver `docs/03-plano-de-testes.md` para o detalhamento por caso de teste.

## Engenharia de software

A pasta [`docs/`](docs) documenta:

1. [`01-requisitos.md`](docs/01-requisitos.md) — escopo, atores, requisitos funcionais/não
   funcionais, casos de uso e critérios de aceite.
2. [`02-arquitetura-design.md`](docs/02-arquitetura-design.md) — módulos, decisões de
   arquitetura (modo demo e checksum de integridade, com contexto/decisão/consequência),
   contrato REST e modelo de dados.
3. [`03-plano-de-testes.md`](docs/03-plano-de-testes.md) — casos de teste por módulo e
   definition of done.
4. [`relatorio-tecnico.pdf`](docs/relatorio-tecnico.pdf) — relatório técnico consolidado do
   protótipo original (fonte em [`relatorio-tecnico.tex`](docs/relatorio-tecnico.tex));
   ainda descreve a versão com módulo nativo (NDK/JNI) e será atualizado numa próxima revisão.

## Estrutura do projeto

```
mobile-os-campo/
├── domain/   # Kotlin puro: modelos, portas (interfaces de repositório) e casos de uso
├── data/     # Retrofit, Room, DataStore e o data source fake do modo demo
├── app/      # UI Compose (MVVM), navegação, DI (Hilt) e WorkManager
└── docs/     # Documentação de engenharia de software
```
