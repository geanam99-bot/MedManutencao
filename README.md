# MedManutenção

Aplicativo Android nativo para organizar equipamentos de saúde e acompanhar suas manutenções preventivas.

## Objetivo

Facilitar o controle de equipamentos por meio de cadastro, identificação por QR Code e histórico de manutenções, apoiando a organização das rotinas de manutenção preventiva.

## Integrantes

- Murilo Amaral
- Geana Manuella Nunes

## Funcionalidades

- Cadastro, listagem, pesquisa, edição e exclusão de equipamentos.
- Validação dos campos obrigatórios e das datas informadas.
- Geração e visualização de QR Code individual para cada equipamento, com identificador e número de patrimônio.
- Registro de manutenções associado ao equipamento.
- Histórico com edição e exclusão individual de registros.
- Exclusão de equipamento com remoção do histórico relacionado em uma única transação Room.
- Painel com total de equipamentos, manutenções vencidas e próximas dos próximos 30 dias.
- Preferência de tema escuro persistida com DataStore.
- Consumo de API REST com Retrofit, exibindo estados de carregamento, sucesso e erro.
- Interface declarativa com Jetpack Compose e Material Design 3.

## Arquitetura e organização

O projeto segue a separação em camadas:

`Jetpack Compose (UI) → MedViewModel (StateFlow) → MedRepository → Room / Retrofit / DataStore`

Principais arquivos:

- `MainActivity.kt`: navegação e telas Compose.
- `data/Models.kt`: entidades e modelos de dados, incluindo a relação equipamento-manutenções.
- `data/Database.kt`: banco Room, DAOs, consultas reativas e operação transacional de exclusão.
- `data/Repository.kt`: regras de acesso aos dados e validações.
- `ui/MedViewModel.kt`: estado da interface e operações assíncronas.
- `ui/ViewModelFactory.kt`: criação do ViewModel e dependências.
- `data/Network.kt`: serviço Retrofit para a API de demonstração.
- `data/PreferencesRepository.kt`: persistência da preferência de tema.

## Tecnologias

Kotlin, Jetpack Compose, Material 3, Navigation Compose, MVVM, StateFlow, Room, DataStore Preferences, Retrofit, Gson, Coroutines e ZXing (geração de QR Code).

## Como executar

1. Abra a pasta raiz do projeto no Android Studio.
2. Use JDK 17.
3. Aguarde a sincronização das dependências do Gradle.
4. Execute o aplicativo em um emulador ou dispositivo Android.

## Roteiro de validação manual

1. Cadastre um equipamento preenchendo nome, patrimônio, localização e datas válidas.
2. Edite o equipamento e confira se os dados permanecem salvos ao sair e voltar à tela.
3. Gere o QR Code do equipamento e confira se o patrimônio exibido corresponde ao cadastro.
4. Registre uma manutenção para o equipamento.
5. Edite a manutenção e confirme a atualização no histórico.
6. Exclua uma manutenção e confirme sua remoção.
7. Exclua um equipamento e confirme que seu histórico também foi removido.
8. Ative o tema escuro, feche e abra o aplicativo e confira se a preferência foi mantida.
9. Abra a tela de API e teste os estados de carregamento e atualização com conexão disponível.

## Observações importantes

- A API JSONPlaceholder é utilizada apenas como demonstração de integração REST. Seus dados não representam equipamentos ou informações médicas reais.
- O QR Code gerado identifica o equipamento no aplicativo; a leitura por câmera/scanner não faz parte desta versão.
- Este projeto é um MVP acadêmico e não substitui sistemas regulatórios, laudos técnicos ou protocolos de segurança para equipamentos médicos.
- A compilação e os testes em dispositivo devem ser executados no Android Studio antes da entrega, pois este pacote foi preparado sem acesso ao Android SDK/Gradle do ambiente de desenvolvimento.
