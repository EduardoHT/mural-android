# Mural

Organizador pessoal de atividades e projetos para Android. Reúne tarefas, prazos e uma visão semanal em uma interface nativa, com armazenamento no dispositivo e funcionamento offline.

[Baixar versões](https://github.com/EduardoHT/mural-android/releases) · [Histórico de versões](CHANGELOG.md) · [Relatório de validação](VALIDATION.md)

## Funcionalidades

- Cadastro e edição de atividades com projeto, prazo e observações.
- Acompanhamento dos estados pendente, executando e concluída.
- Busca por nome da atividade ou projeto.
- Filtros para todas as atividades, pendentes e concluídas.
- Ordenação por urgência, prazo e título, reunindo atividades de diferentes projetos.
- Agenda semanal com navegação entre semanas e retorno à semana atual.
- Persistência local das atividades com DataStore.

Cada instalação começa com um mural vazio. O aplicativo dispensa cadastro e conexão de rede para utilizar essas funções.

## Avaliação independente

O APK do Mural funciona inteiramente no Android, sem servidor, conta, Firebase ou arquivos externos. O site pessoal que originou o conceito não faz parte deste aplicativo.

Nenhum caminho, token, banco de dados ou serviço privado do autor é necessário. As ferramentas de desenvolvimento são instaladas pelo avaliador; as dependências Gradle são baixadas de repositórios públicos na primeira compilação. O uso das funcionalidades Android ainda requer validação em dispositivo ou emulador, conforme [VALIDATION.md](VALIDATION.md).

## Tecnologias utilizadas

| Tecnologia | Aplicação |
| --- | --- |
| Kotlin 2.1.20 | Modelos, validação e regras de prioridade |
| Jetpack Compose | Interface declarativa nativa |
| Material 3 | Componentes e apresentação visual |
| ViewModel e StateFlow | Estado da interface e operações assíncronas |
| Coroutines | Leitura e gravação dos dados |
| Preferences DataStore 1.1.4 | Persistência local transacional |
| Java Time | Datas e cálculo de urgência |
| JUnit 4 e Compose UI Test | Testes de domínio e fluxo de interface |
| Gradle 8.10.2 e Android Gradle Plugin 8.8.2 | Compilação e empacotamento |

O projeto utiliza Compose BOM 2025.04.00, JDK 17 e Android SDK 35.

## Requisitos

- Android 8.0 ou posterior para instalar o aplicativo.
- JDK 17 e Android SDK 35 para compilar o projeto.
- Dispositivo Android ou emulador inicializado para executar os testes de interface.

## Instalação

### Instalar o APK publicado, sem compilar

1. Na [release 0.1.1](https://github.com/EduardoHT/mural-android/releases/tag/v0.1.1), abra **Assets** e baixe `mural-0.1.1-debug.apk`.
2. No Android compatível, abra o arquivo e autorize a instalação por essa origem quando o sistema solicitar. Alternativamente, use o ADB do Android SDK Platform-Tools, com depuração USB autorizada:

```sh
adb devices
adb install -r "mural-0.1.1-debug.apk"
```

Execute o comando na pasta do download e confira que o dispositivo aparece como `device`, não `unauthorized`. Depois abra **Mural** na lista de aplicativos. O arquivo `SHA256SUMS.txt` da release permite conferir a integridade do download.

Se aparecer `INSTALL_FAILED_UPDATE_INCOMPATIBLE`, existe uma instalação assinada com outra chave, como um build feito por outra pessoa. Use outro dispositivo/perfil ou remova a instalação anterior antes de instalar; a remoção apaga os dados locais. `-r` não permite trocar a chave de assinatura.

### Preparar a compilação a partir das fontes

Instale Git, JDK 17 e as ferramentas Android. No SDK Manager do Android Studio, instale **Android SDK Platform 35**, **Android SDK Build-Tools 35.0.0** e **Android SDK Platform-Tools** e aceite as licenças apresentadas. Consulte o [SDK Manager oficial](https://developer.android.com/studio/intro/update#sdk-manager).

Configure `JAVA_HOME` para o JDK 17. Configure `ANDROID_HOME` para a pasta do SDK e adicione `platform-tools` ao `PATH` se usar ADB no terminal. Como alternativa à variável do SDK, crie `local.properties` na raiz do clone com `sdk.dir=/caminho/do/seu/sdk`; no Windows, prefira barras `/`, por exemplo `sdk.dir=D:/Android/Sdk`. Esse arquivo é específico de cada ambiente e não é distribuído.

No PowerShell, execute `java -version`, confirme a versão 17 e invoque o wrapper com `./gradlew.bat` (ou `.\gradlew.bat`). No Linux/macOS, use `./gradlew`; se extrair um ZIP e perder a permissão de execução, use `chmod +x gradlew`. É necessário acesso à internet para baixar a distribuição Gradle e as dependências na primeira execução; não é necessário instalar Gradle separadamente.

O APK de desenvolvimento está disponível na página de versões. Também é possível instalar um APK compilado localmente por ADB:

```sh
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

O identificador do aplicativo é `br.com.mural.app`. Os APKs disponibilizados nesta fase utilizam assinatura de desenvolvimento.

## Uso

1. Abra o aplicativo e toque em **+ Atividade**.
2. Informe o título e, se necessário, o projeto, o prazo e as observações.
3. Digite o prazo no formato **AAAA-MM-DD**, por exemplo, `2027-01-15`. Deixe o campo vazio para atividades sem prazo.
4. Toque em **Salvar**. A atividade aparecerá na lista conforme sua prioridade.
5. Use **Iniciar**, **Concluir** e **Reabrir** para acompanhar o andamento.
6. Use a busca e os filtros para localizar atividades.
7. Abra **Agenda semanal** para consultar os prazos de cada dia. As opções **Anterior**, **Hoje** e **Próxima** controlam a semana exibida.

O editor mantém as informações preenchidas quando a validação encontra um problema. Falhas de leitura ou gravação são apresentadas na interface.

### Critérios de prioridade

A prioridade considera os dias de calendário entre a data atual e o prazo.

| Prioridade | Prazo |
| --- | --- |
| 1 | Atividades vencidas ou com prazo em até 2 dias |
| 2 | De 3 a 7 dias |
| 3 | De 8 a 10 dias |
| 4 | De 11 a 15 dias |
| 5 | A partir de 16 dias |
| Sem data | Atividades sem prazo, exibidas após as atividades datadas |

Empates são resolvidos pelo prazo e pelo título, desconsiderando diferenças entre maiúsculas e minúsculas. A agenda apresenta as atividades que têm prazo em cada dia da semana.

### Validação dos campos

| Campo | Regra |
| --- | --- |
| Atividade | Obrigatória, com até 300 caracteres |
| Projeto | Opcional, com até 100 caracteres |
| Prazo | Opcional, com data de calendário válida |
| Observações | Opcionais, com até 1.500 caracteres |

## Compilação

```sh
git clone https://github.com/EduardoHT/mural-android.git
cd mural-android
./gradlew testDebugUnitTest assembleDebug
```

No PowerShell, utilize `.\gradlew.bat` no lugar de `./gradlew`. O Gradle Wrapper define a versão da ferramenta e verifica o checksum da distribuição.

O APK resultante fica em `app/build/outputs/apk/debug/app-debug.apk`. Para configurar as ferramentas em outro disco, defina `JAVA_HOME`, `ANDROID_HOME` e `GRADLE_USER_HOME` antes da compilação.

## Roteiro de verificação funcional

Este roteiro descreve os resultados esperados para a avaliação manual; não representa uma execução Android já concluída.

1. Em uma instalação nova, confirme que a lista está vazia e crie uma atividade com título, projeto, observações e prazo dentro da semana atual.
2. Confira os dados no cartão, edite o título e salve. Busque pelo novo título e pelo projeto.
3. Use **Iniciar**, **Concluir** e **Reabrir**, conferindo os estados e os filtros. O filtro **Pendentes** mostra somente o estado Pendente; atividades em execução aparecem em **Todas**.
4. Abra **Agenda semanal**, confira a atividade no dia do prazo e navegue pelas semanas.
5. Feche e reabra o aplicativo; as atividades devem permanecer. Ative o modo avião e repita uma edição: a persistência é local.
6. Tente salvar uma atividade sem título ou com prazo `2027-02-30`. O editor deve mostrar erro e preservar o preenchimento.

## Arquitetura

```text
Interface Compose
       |
MuralViewModel
       |
TaskRepository
       |
Preferences DataStore
```

| Componente | Responsabilidade |
| --- | --- |
| `Task.kt` | Modelo da atividade, validação e ordenação |
| `TaskRepository.kt` | Leitura e atualização transacional dos registros |
| `MuralViewModel.kt` | Estado, carregamento, gravação e mensagens de erro |
| `MainActivity.kt` | Lista, filtros, editor e agenda semanal |

As atividades recebem identificadores UUID. Uma edição preserva o identificador do registro. A gravação atualiza o conjunto de atividades dentro de uma transação DataStore, e a interface acompanha as alterações pelo fluxo de estado.

## Dados e permissões

As atividades ficam no armazenamento privado do aplicativo. O backup automático está desativado, e a desinstalação remove os dados locais.

O pacote inclui uma permissão interna de assinatura do AndroidX para receptores do próprio aplicativo. O manifesto não solicita acesso à internet, à câmera, ao microfone, aos contatos ou à localização.

## Testes e validação

```sh
# Regras de domínio
./gradlew testDebugUnitTest

# Teste de interface em dispositivo ou emulador conectado
./gradlew connectedDebugAndroidTest
```

Os quatro testes de domínio verificam os limites de prioridade, a ordenação entre projetos, a rejeição de atividades vazias e a rejeição de datas inválidas.

O teste de interface disponível cobre cadastro, recriação da tela e mudanças de status, com captura da interface. A compilação do aplicativo e do pacote de testes foi validada. A execução instrumentada em Android permanece sem validação. Os resultados registrados estão em [VALIDATION.md](VALIDATION.md).

## Escopo da versão

A versão 0.1.1 oferece organização local de atividades e consulta de prazos. Sincronização entre dispositivos, autenticação, notificações, exportação PDF, eventos recorrentes, Pomodoro e pontuação de hábitos estão fora do escopo implementado.
