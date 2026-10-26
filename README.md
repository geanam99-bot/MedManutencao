# MedManutenção

Aplicativo Android nativo para controle de manutenção preventiva de equipamentos de saúde.

## Tema
Catálogo de Projetos Integradores de Extensão & Impacto Social — tema 07: Manutenção Preventiva de Equipamentos de Saúde.

## Integrantes
- Integrante 1: [preencher nome completo]
- Integrante 2: [preencher nome completo]
- Integrante 3: [preencher nome completo]

## Funcionalidades implementadas no MVP
- Cadastro, listagem, edição e exclusão de equipamentos.
- Cadastro de manutenção associado a equipamento.
- Histórico de manutenções.
- Indicadores de manutenção vencida e próxima do vencimento.
- Confirmação de exclusão com AlertDialog.
- Preferência de tema escuro salva no DataStore.
- Consulta de dados de exemplo via Retrofit (JSONPlaceholder), com estados de carregamento, sucesso e erro.

## Arquitetura
UI (Jetpack Compose + Material 3) → ViewModel (StateFlow) → Repository → Room / Retrofit / DataStore.

## Tecnologias
Kotlin, Jetpack Compose, Material 3, Navigation Compose, MVVM, Room, DataStore Preferences, Retrofit, Gson e Coroutines.

## Como executar
1. Abra a pasta do projeto no Android Studio.
2. Aguarde a sincronização do Gradle.
3. Use JDK 17 para compatibilidade com o Android Gradle Plugin.
4. Execute no emulador ou dispositivo Android com depuração USB ativada.

## Observações
- A API de demonstração usa JSONPlaceholder e serve para comprovar o fluxo REST; não representa dados reais de saúde.
- O app é um MVP acadêmico, não substitui sistemas regulatórios, laudos técnicos ou protocolos de segurança de equipamentos médicos.
- Antes da entrega, preencham os nomes dos integrantes, testem no ambiente da equipe e façam commits individuais em branches diferentes.
