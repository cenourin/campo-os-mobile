# Plano de Testes — Campo Mobile

## 1. Estratégia

Testes automatizados em três camadas, cada uma isolada da anterior:

1. **`domain`**: testes JUnit4 puros (JVM, sem Android), usando fakes de repositório escritos
   à mão (sem framework de mock) e Turbine para os fluxos reativos. Não dependem de
   Robolectric nem de dispositivo/emulador — rodam em qualquer ambiente com JDK.
2. **`data`**: Room em memória via Robolectric (`@RunWith(RobolectricTestRunner::class)`) para
   os testes de repositório; MockWebServer para validar o contrato JSON/rotas de
   `OrdemServicoApi` sem rede real; testes diretos do data source fake e dos conversores Room.
3. **`app`**: testes de ViewModel com MockK (mockando os casos de uso, não os repositórios) e
   `kotlinx-coroutines-test`; um teste instrumentado de Compose (`androidTest`) cobrindo a
   tela de login, que roda em dispositivo/emulador via Android Studio.

Esta separação existe porque o domínio não tem nenhuma dependência de Android — é isso que
permite que a maior parte da lógica de negócio seja testada com testes de JVM puros, rápidos
e sem necessidade de emulador (ver `02-arquitetura-design.md`, Seção 1).

## 2. Casos de teste — `domain`

| ID | Caso | Cobre |
|----|------|-------|
| T01 | `StatusOSTest` | Todas as transições válidas/inválidas de `StatusOS.podeTransicionarPara`. |
| T02 | `LoginUseCaseTest` | Rejeição de usuário/senha em branco sem chamar o repositório; sucesso; propagação de falha. |
| T03 | `ConcluirOrdemServicoUseCaseTest` | Rejeição de observação em branco sem gerar checksum; geração do checksum a partir de id+observação+instante e delegação ao repositório. |
| T04 | `IniciarAtendimentoUseCaseTest` | Transição válida (`ABERTA`→`EM_ANDAMENTO`) e falha ao iniciar uma OS já concluída. |
| T05 | `SincronizarPendenciasUseCaseTest` | Repasse da contagem de pendências confirmadas. |
| T06 | `ObservarOrdensDoTecnicoUseCaseTest` | Repasse reativo (Turbine) das atualizações do repositório. |
| T07 | `ObservarSessaoUseCaseTest` / `LogoutUseCaseTest` | Sessão emite `null` → `Tecnico` após login, e volta a `null` após logout. |
| T08 | `AtualizarOrdensDoTecnicoUseCaseTest` / `ObservarQuantidadePendenteUseCaseTest` | Delegação ao repositório e repasse reativo da contagem de pendências. |

## 3. Casos de teste — `data`

| ID | Caso | Cobre |
|----|------|-------|
| T09 | `FakeOrdemServicoDataSourceTest` | Listagem das 3 OS de demonstração; início/conclusão de atendimento preenchendo os campos esperados; erro ao operar sobre OS inexistente. |
| T10 | `ConvertersTest` | Serialização/desserialização round-trip da lista de itens (incluindo lista vazia). |
| T11 | `OrdemServicoApiTest` | Contrato JSON e rotas de `listarOrdens`/`concluirOrdem` contra um `MockWebServer`, sem rede real. |
| T12 | `OrdemServicoRepositoryImplTest` | Com Room em memória (Robolectric): `iniciarAtendimento` marca a OS como pendente; falha ao iniciar uma OS já concluída; `sincronizarPendencias` confirma junto ao backend fake e limpa a flag em caso de sucesso, e a mantém em caso de falha simulada. |

## 4. Casos de teste — `app`

| ID | Caso | Cobre |
|----|------|-------|
| T13 | `LoginViewModelTest` | Estado de sucesso (`loginRealizadoComSucesso`) e de falha (mensagem de erro), com casos de uso mockados (MockK). |
| T14 | `OrdensListViewModelTest` | Ao surgir uma sessão, dispara a atualização remota uma única vez e reflete nome/lista/pendências no estado; `sincronizarAgora` aciona o `SyncScheduler`; `sair` chama o caso de uso de logout. |
| T15 | `OrdemDetailViewModelTest` | Carrega a OS correspondente ao id da rota (`SavedStateHandle`); estado sem erro após iniciar atendimento com sucesso; mensagem de erro exibida após falha ao concluir. |
| T16 | `LoginScreenTest` (instrumentado) | Atalho de credenciais de demonstração preenche os campos; digitação no campo de usuário atualiza o texto exibido. |

## 5. Como executar

```bash
# Domínio, dados e ViewModels (JVM, sem emulador)
./gradlew :domain:test :data:testDebugUnitTest :app:testDebugUnitTest

# Teste instrumentado de Compose (exige dispositivo/emulador conectado)
./gradlew :app:connectedDebugAndroidTest
```

> Este ambiente de desenvolvimento não possui Android SDK/emulador/Gradle instalado — os
> comandos acima devem ser executados no Android Studio (ver `README.md` do projeto).

## 6. Definition of Done

- [x] Todo caso de uso do domínio tem teste unitário cobrindo o caminho feliz e ao menos um
  caminho de erro/validação.
- [x] `OrdemServicoRepositoryImpl` tem teste cobrindo sucesso e falha de sincronização.
- [x] O contrato REST tem teste contra um servidor HTTP de teste (sem rede real).
- [x] Todo ViewModel tem teste cobrindo o estado de sucesso e ao menos um estado de erro.
- [x] Nenhum teste depende de uma chave de API, backend real ou conexão de rede.
- [x] O checksum de integridade (NDK) é exercitado indiretamente pelos testes de
  `ConcluirOrdemServicoUseCase` através da porta `ChecksumGenerator` (um fake substitui a
  implementação nativa nos testes de domínio, já que JNI não roda em uma JVM de teste pura).
