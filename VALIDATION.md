# Validação da versão 0.1.1

Verificação realizada em 18/12/2026.

| Verificação | Resultado |
| --- | --- |
| Compilação do aplicativo | Aprovada |
| Compilação do pacote de teste Android | Aprovada |
| Testes de domínio JUnit | 4 aprovados, zero falhas |
| Assinatura do APK de desenvolvimento | APK Signature Scheme v2 verificada |
| Permissões do pacote | Permissão interna de assinatura AndroidX |
| Teste instrumentado em Android | Sem execução validada |

Os testes de domínio verificam datas inválidas, atividade vazia, limites de prioridade e ordenação entre projetos. O teste instrumentado disponível cobre cadastro, recriação da tela e alterações de status, com captura da interface.

Compilação com JDK 17, Gradle 8.10.2, Android Gradle Plugin 8.8.2, Kotlin 2.1.20, SDK 35 e Compose BOM 2025.04.00. O teste instrumentado requer um dispositivo Android ou emulador inicializado.

O aplicativo utiliza código de versão 2. A compilação da versão 0.1.1 executou 67 tarefas e aprovou os quatro testes de domínio.
