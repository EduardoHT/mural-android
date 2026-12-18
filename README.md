# Mural para Android

Organizador de atividades e projetos em Kotlin e Jetpack Compose. O mural inicia vazio e armazena atividades no dispositivo com DataStore. A lista calcula urgência pelo prazo, permite busca, edição, mudança de status e consulta semanal.

## Compilação

Requer JDK 17 e Android SDK 35. O Gradle Wrapper fixa a versão 8.10.2. Abra a pasta no Android Studio ou execute:

```sh
./gradlew testDebugUnitTest assembleDebug
```

O APK de desenvolvimento é gerado em `app/build/outputs/apk/debug/app-debug.apk`. A versão inicial é 0.1.0.

No Windows, use `gradlew.bat`. Para armazenar ferramentas e caches em outro disco, defina `JAVA_HOME`, `ANDROID_HOME` e `GRADLE_USER_HOME` antes de executar a compilação.

## Organização

`Task.kt` concentra validação e ordenação. `TaskRepository` grava mudanças em transações DataStore. `MuralViewModel` mantém estado e erros. `MainActivity` apresenta a lista, o editor e a agenda em Compose.

## Dados e acesso

O aplicativo utiliza armazenamento privado do Android e desativa backup automático. O pacote inclui uma permissão interna de assinatura do AndroidX para receptores do próprio aplicativo. A versão 0.1.0 funciona localmente. A desinstalação remove os dados locais. Sincronização Firebase, autenticação, notificações, exportação PDF, eventos recorrentes, Pomodoro e pontuação de hábitos não fazem parte desta versão.

## Verificação

Os quatro testes de domínio passaram na compilação de 18/12/2026. Eles cobrem limites de prioridade, datas inválidas e ordenação entre projetos. O teste instrumentado cria uma atividade, recria a tela, altera o status e registra uma captura de tela.

Para executar o teste instrumentado com um emulador conectado:

```sh
./gradlew connectedDebugAndroidTest
```
