# Arquitetura e Design — Campo Mobile

## 1. Visão geral

```
┌─────────────────────────────┐
│   ui/ (Compose + ViewModel)  │  presentation
│  Login · OrdensList · Detail │
└──────────────┬───────────────┘
               │ chama casos de uso
┌──────────────▼───────────────┐
│      domain/ (Kotlin puro)    │  domain
│ modelos · casos de uso        │
│ portas: *Repository,          │
│ ChecksumGenerator              │
└──────────────┬───────────────┘
               │ implementa as portas
┌──────────────▼───────────────┐
│         data/ (Android lib)   │  data
│ Retrofit ⇄ Room ⇄ DataStore    │
│ FakeOrdemServicoDataSource     │
│ (modo demo, BuildConfig)       │
└───────────────────────────────┘

┌───────────────────────────────┐
│   app/ (Android application)  │
│ IntegrityChecker (Kotlin) ────▶ ChecksumGenerator (implementa a porta do domain)
│ SyncWorker/SyncScheduler ─────▶ WorkManager
└───────────────────────────────┘
```

O módulo `domain` não depende de Android nem dos módulos `data`/`app` — apenas o contrário.
Isso é o que permite testar 100% das regras de negócio (`ConcluirOrdemServicoUseCase`,
`StatusOS.podeTransicionarPara`, etc.) como testes JVM puros, sem Robolectric nem
instrumentação (ver `03-plano-de-testes.md`).

## 2. Módulos

| Módulo | Tipo | Responsabilidade |
|--------|------|-------------------|
| `domain` | `kotlin("jvm")` | Modelos (`OrdemServico`, `StatusOS`, `Tecnico`...), portas (`OrdemServicoRepository`, `AuthRepository`, `ChecksumGenerator`) e casos de uso — um por ação de negócio. |
| `data` | biblioteca Android | Implementações das portas: Retrofit (API real), Room (cache offline + fila de pendências), DataStore (sessão), e o data source fake usado em modo demo. |
| `app` | aplicação Android | UI em Jetpack Compose (MVVM), navegação, DI (Hilt), sincronização em segundo plano (WorkManager) e o adaptador do checksum de integridade (Kotlin puro). |

## 3. Decisão de arquitetura: modo demonstração seletor em tempo de build

**Contexto.** O app precisa demonstrar consumo de API REST (pedido explícito da vaga de
referência), mas não deve exigir que quem avalie o portfólio suba um backend para testá-lo.

**Decisão.** `data/build.gradle.kts` define `BuildConfig.DEMO_MODE = true` por padrão.
`DataSourceModule` (Hilt) seleciona, em tempo de build, entre `FakeOrdemServicoDataSource`/
`FakeAuthDataSource` (implementações em memória, com dados de exemplo e latência simulada) e
`RetrofitOrdemServicoDataSource`/`RetrofitAuthDataSource` (API real, contrato na Seção 5).
Ambas as famílias implementam as mesmas interfaces (`OrdemServicoRemoteDataSource`,
`AuthRemoteDataSource`); o restante do app — repositórios, casos de uso, ViewModels — depende
apenas dessas interfaces e não sabe qual implementação está ativa.

**Consequência.** O app é 100% executável e avaliável sem infraestrutura externa, e passaria a
consumir uma API real apenas desligando a flag e apontando `NetworkModule` para uma URL real —
sem alterar nenhuma linha de código de UI, ViewModel ou caso de uso. O mesmo princípio de
*fallback determinístico* é usado nos outros projetos deste portfólio (ver
`estagio-ia-automacao-cyberseguranca/`), aplicado aqui à escala de um app mobile.

## 4. Decisão de arquitetura: checksum de integridade em Kotlin puro

**Contexto.** O app tem uma necessidade real de integridade de dados: uma OS pode ser
concluída em campo sem conexão e ficar em cache local por horas antes de sincronizar — é
desejável poder detectar corrupção acidental desse registro (ex.: escrita parcial, bug de
serialização) entre a conclusão e a confirmação do backend. A primeira versão deste projeto
(`campo-os-mobile`) calculava esse checksum em C++ via NDK/JNI; o `.so` compilado do módulo
nativo e bibliotecas prebuilt do toolchain daquela época (ex. `datastore`, `graphics-path`)
não estavam alinhadas a página de 16 KB, o que o Android passou a sinalizar como
incompatibilidade ("This app isn't 16 KB compatible"). Como o cálculo é um hash simples e não
depende de nenhuma API exclusiva do NDK, a forma mais direta de eliminar essa classe de
problema é não ter módulo nativo.

**Decisão.** O domínio define a porta `ChecksumGenerator` (`fun interface`, uma única função
`gerar(entrada: String): String`). `ConcluirOrdemServicoUseCase` monta a entrada
(`"$ordemId|$observacao|$timestamp"`) e delega a ela — sem saber como o checksum é calculado.
O adaptador real, `IntegrityChecker` (módulo `app`), implementa essa porta em Kotlin puro,
calculando o mesmo hash FNV-1a de 64 bits que a versão nativa calculava sobre a entrada.

**Consequência e limitação documentada.** FNV-1a é determinístico e extremamente rápido, mas
**não é uma primitiva criptográfica** — não resiste a um adversário que conheça o algoritmo e
queira forjar um checksum válido para dados adulterados. Ele resolve o problema real do
escopo deste protótipo (detectar corrupção acidental do cache local), não o de assinatura
digital com garantias contra adulteração maliciosa. Uma evolução para esse cenário está
descrita na Seção 8 do relatório técnico (`relatorio-tecnico.tex`).

## 5. Contrato REST (consumido quando `DEMO_MODE = false`)

| Rota | Método | Descrição |
|------|--------|-----------|
| `/api/v1/auth/login` | `POST` | Recebe `{usuario, senha}`, retorna `{tecnicoId, nome, token}`. |
| `/api/v1/tecnicos/{tecnicoId}/ordens` | `GET` | Lista as OS atribuídas ao técnico. |
| `/api/v1/ordens/{ordemId}/iniciar` | `PATCH` | Marca a OS como `EM_ANDAMENTO`. |
| `/api/v1/ordens/{ordemId}/concluir` | `PATCH` | Recebe `{observacao, concluidaEmEpochMillis, checksum}`, marca a OS como `CONCLUIDA`. |

O backend que implementaria este contrato não faz parte deste repositório (ver Seção 3). O
contrato é validado, sem rede real, por um teste de integração com MockWebServer (ver
`data/src/test/.../remote/OrdemServicoApiTest.kt`).

## 6. Modelo de dados local (Room)

Tabela `ordens_servico` (uma linha por OS, no dispositivo do técnico):

| Coluna | Tipo | Descrição |
|--------|------|-----------|
| `id` | `TEXT` (PK) | Identificador da OS. |
| `tecnicoId` | `TEXT` | Técnico ao qual a OS está atribuída (permite múltiplos técnicos no mesmo cache, se necessário). |
| `clienteId/clienteNome/clienteEndereco/clienteTelefone` | `TEXT` | Dados do cliente, achatados na própria tabela (relação 1:1 por OS, sem necessidade de tabela separada neste escopo). |
| `itens` | `TEXT` (JSON) | Lista de itens de serviço, serializada via `Converters` (kotlinx.serialization). |
| `status` | `TEXT` | `ABERTA` / `EM_ANDAMENTO` / `CONCLUIDA` / `CANCELADA`. |
| `criadaEmEpochMillis` / `concluidaEmEpochMillis` | `INTEGER` | Timestamps. |
| `observacaoConclusao` / `checksumConclusao` | `TEXT?` | Preenchidos na conclusão. |
| `pendenteSincronizacao` | `INTEGER` (boolean) | `true` enquanto a mudança de status mais recente não foi confirmada pelo backend. |

## 7. Tratamento de erros e resiliência

- Falha de rede ao **buscar** OS (`atualizarOrdensDoTecnico`): a UI mantém o cache local
  (Room) intacto e exibe a mensagem de erro, sem apagar dados já sincronizados.
- Falha de rede ao **sincronizar pendências**: cada item é tratado individualmente
  (`runCatching` por item em `OrdemServicoRepositoryImpl.sincronizarPendencias`) — uma
  falha isolada não interrompe a tentativa dos demais itens da fila, e o item que falhou
  permanece `pendenteSincronizacao = true` para a próxima janela do `SyncWorker`
  (retentativa exponencial via `WorkManager`).
- Transições de status inválidas (ex.: concluir uma OS `ABERTA`) são rejeitadas tanto no
  domínio (`StatusOS.podeTransicionarPara`) quanto na camada de dados, antes de qualquer
  chamada de rede.

## 8. Padrões de projeto do Android Studio adotados

- **Gradle version catalogs** (`gradle/libs.versions.toml`) como fonte única de versões,
  em vez de números de versão espalhados pelos `build.gradle.kts`.
- **Plugin de compilador do Compose desacoplado do Kotlin**
  (`org.jetbrains.kotlin.plugin.compose`), padrão desde Kotlin 2.0, substituindo a antiga
  opção `composeOptions.kotlinCompilerExtensionVersion`.
- **KSP** (não `kapt`) para os processadores de anotação de Room e Hilt.
- Estrutura multi-módulo (`app` / `domain` / `data`) alinhada a Clean Architecture, com
  `domain` sem nenhuma dependência de Android — pré-requisito para os testes descritos em
  `03-plano-de-testes.md`.
