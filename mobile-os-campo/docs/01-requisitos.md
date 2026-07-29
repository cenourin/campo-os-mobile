# Documento de Requisitos — Campo Mobile (Painel do Técnico de Campo)

## 1. Objetivo

Aplicativo Android (Kotlin, Jetpack Compose, MVVM + Clean Architecture) para técnicos de
campo consultarem e atualizarem, em campo e com suporte offline, as ordens de serviço (OS)
atribuídas a eles. Projeto de portfólio pessoal, desenhado para demonstrar o perfil técnico
comumente pedido em vagas de **Estágio em Desenvolvimento Android**: Kotlin, fundamentos de
Android, consumo de API REST, arquitetura MVVM/Clean Architecture e Android NDK (diferencial).

## 2. Escopo

**Dentro do escopo:** autenticação do técnico; listagem das OS atribuídas com cache local;
início de atendimento; conclusão de OS com observação técnica e checksum de integridade
gerado nativamente (NDK/JNI); fila de pendências de sincronização; sincronização em segundo
plano (WorkManager, periódica e sob demanda); modo demonstração com data source fake em
memória, para o app ser 100% executável sem nenhum backend real.

**Fora do escopo:** cadastro/gestão de clientes ou catálogo de serviços (assumidos como já
existentes no backend consumido); anexos de fotos na conclusão da OS; geolocalização ou
roteirização de visitas; múltiplos perfis de usuário (apenas o perfil técnico); notificações
push.

## 3. Atores

- **Técnico de campo**: usuário final do app.
- **Backend REST**: não faz parte deste repositório. O contrato está descrito na Seção 5 de
  `02-arquitetura-design.md`; em modo demonstração (padrão) ele é substituído por um data
  source fake em memória (ver `data/remote/fake/`).
- **WorkManager**: agendador do sistema operacional Android que executa a sincronização em
  segundo plano.

## 4. Requisitos funcionais

| ID | Descrição | Prioridade |
|----|-----------|------------|
| RF01 | O app deve autenticar o técnico por usuário e senha, retornando erro claro em caso de credenciais inválidas. | Alta |
| RF02 | O app deve listar as OS atribuídas ao técnico autenticado, servidas a partir de um cache local (Room) atualizado a cada sincronização. | Alta |
| RF03 | O app deve permitir iniciar o atendimento de uma OS `ABERTA`, movendo-a para `EM_ANDAMENTO`. | Alta |
| RF04 | O app deve permitir concluir uma OS `EM_ANDAMENTO`, exigindo uma observação técnica não vazia e gerando um checksum de integridade nativo (NDK/JNI) sobre os dados da conclusão. | Alta |
| RF05 | O app deve manter uma fila local de mudanças de status ainda não confirmadas pelo backend, funcionando integralmente offline. | Alta |
| RF06 | O app deve reenviar automaticamente, em segundo plano, as pendências de sincronização quando houver conectividade (a cada 15 minutos, com retentativa exponencial em caso de falha). | Alta |
| RF07 | O app deve permitir à(o) técnica(o) disparar a sincronização manualmente ("Sincronizar agora"). | Média |
| RF08 | O app deve funcionar em modo demonstração por padrão (dados fake em memória), sem exigir nenhuma infraestrutura de backend para ser avaliado. | Alta |
| RF09 | O app deve permitir logout, encerrando a sessão local persistida. | Média |

## 5. Requisitos não funcionais

| ID | Descrição |
|----|-----------|
| RNF01 | *Offline-first*: leitura da lista de OS e as ações de iniciar/concluir atendimento devem funcionar a partir do cache local mesmo sem conectividade. |
| RNF02 | Nenhuma credencial ou URL de backend real deve ser versionada; configuração de ambiente real ficaria em `local.properties` (não commitado), nunca no código. |
| RNF03 | Falha de rede durante a sincronização não deve descartar a pendência local: o item permanece na fila para nova tentativa (RF06). |
| RNF04 | O checksum de integridade da conclusão de OS deve ser calculado em código nativo (C++/NDK via JNI), diferencial técnico citado na vaga de referência. |
| RNF05 | O domínio (regras de negócio) deve ter cobertura de testes automatizados sem depender de Android, rede ou banco de dados reais. |
| RNF06 | `minSdk` 26 (Android 8.0+), Kotlin 2.1, Jetpack Compose + Material 3, seguindo os padrões de projeto mais recentes do Android Studio (Gradle version catalogs, plugin de compilador do Compose desacoplado do Kotlin, KSP). |

## 6. Casos de uso

### UC01 — Autenticar
1. Técnico informa usuário e senha na tela de login.
2. App valida localmente que os campos não estão vazios.
3. App delega a autenticação (real ou fake, conforme o modo) e, em caso de sucesso, persiste
   a sessão localmente e navega para a lista de OS.
4. Em caso de falha, exibe a mensagem de erro sem sair da tela de login.

### UC02 — Listar e atualizar ordens de serviço
1. Ao detectar uma sessão ativa, o app busca as OS do técnico no backend (ou no fake) e
   atualiza o cache local.
2. A lista exibida é sempre a do cache local (Room), atualizada reativamente.
3. O técnico pode puxar a lista para atualizar manualmente (pull-to-refresh).

### UC03 — Iniciar atendimento
1. Técnico abre uma OS `ABERTA` e toca em "Iniciar atendimento".
2. App valida a transição de status e atualiza o registro local, marcando-o como pendente de
   sincronização.

### UC04 — Concluir ordem de serviço
1. Técnico abre uma OS `EM_ANDAMENTO`, escreve uma observação de conclusão obrigatória e toca
   em "Concluir OS".
2. App gera um checksum de integridade nativo (NDK) a partir do id da OS, da observação e do
   instante da conclusão.
3. App atualiza o registro local (status `CONCLUIDA`, observação, checksum, timestamp) e o
   marca como pendente de sincronização.

### UC05 — Sincronizar pendências
1. Periodicamente (a cada 15 min, com conectividade) ou sob demanda, o app reenvia ao backend
   cada mudança de status pendente.
2. Pendências confirmadas com sucesso são removidas da fila; falhas permanecem para nova
   tentativa, com backoff exponencial.

### UC06 — Sair (logout)
1. Técnico toca em "Sair".
2. App limpa a sessão local persistida e retorna à tela de login.

## 7. Critérios de aceite

- O app abre diretamente na tela de login (ou na lista de OS, se já houver sessão ativa),
  sem exigir rede, em modo demonstração (padrão).
- Login com as credenciais de demonstração (`tecnico.demo` / `campo123`) navega para uma
  lista com 3 OS de exemplo.
- Iniciar atendimento e concluir uma OS atualizam o status imediatamente na UI (via Room) e
  marcam a OS como pendente até a confirmação da sincronização.
- O checksum de integridade é exibido na tela de detalhe após a conclusão da OS.
- `./gradlew testDebugUnitTest` (módulos `domain`, `data` e `app`) executa com sucesso.
