# Radar Solar

App Android nativo em português para observar o Sol, consultar boletins de clima espacial, registrar eventos por conta local e estudar conceitos em uma enciclopédia offline. Autor: **Alécio Vieira da Silva**. Disciplina: Desenvolvimento de Dispositivos Móveis. Professor: Crispim Luiz Martins.

- [Relatório técnico ilustrado](docs/Radar_Solar_Relatorio_Tecnico.pdf)
- [Repositório](https://github.com/alecioADS/RadarSolarMobile)
- [Release da entrega acadêmica](https://github.com/alecioADS/RadarSolarMobile/releases/tag/v1.0.0-entrega)
- [Origem e reprodução das capturas](docs/CAPTURAS.md)

A release reúne PDF, ZIP do projeto e APK de debug. A publicação é verificada separadamente no resumo local da entrega.

## Abrir e executar

1. Descompacte o ZIP da entrega e abra a pasta `RadarSolar` no Android Studio.
2. Use **JDK 21**, instale **SDK Android 35** e aguarde o Gradle Sync. O primeiro build requer internet.
3. O Android Studio deve localizar o SDK e criar `local.properties`; esse arquivo pessoal não acompanha o ZIP.
4. Selecione o módulo `app` e um aparelho/emulador **Android 8.0/API 26 ou superior**; clique em Run. Também há tarefas portáveis em `.run/`.

```sh
./gradlew assembleDebug testDebugUnitTest
./gradlew connectedDebugAndroidTest
./gradlew installDebug
```

No Windows, use `gradlew.bat`. Configure JAVA_HOME para o JDK 21 da sua máquina, se necessário. O wrapper está incluído; não é necessário instalar Gradle globalmente. O projeto usa o resolvedor Foojay 0.10.0 para critérios de JDK 21.

APK gerado: `app/build/outputs/apk/debug/app-debug.apk`. O arquivo `Radar_Solar.apk` da entrega é um build **debug**, instalável diretamente no dispositivo; autorize a instalação pela fonte escolhida quando o Android solicitar. Não há serviço de autenticação externo nem chave de API a configurar. O APK local e o da CI podem ter assinaturas de debug diferentes, embora usem o mesmo código documentado.

## Demonstrar

Crie uma conta e entre. Em **Sol**, alterne 171 Å/304 Å; em **Alertas**, atualize e expanda um boletim. Toque **Salvar evento**, adicione título/anotação e confira em **Salvos**. No **Início > Conhecimento**, pesquise “CME”, leia o artigo e use os botões fixos de retorno. A barra inferior contém Início, Sol, Alertas e Salvos. Sair encerra a sessão local.

Consultas atuais e links externos exigem internet. Catálogo e eventos persistidos funcionam localmente. Quando uma consulta falha, um cache anterior é identificado como tal, com sua data; sem cache o app mostra indisponibilidade. Os horários são exibidos em UTC. O horário solar é **Consultada em**, sem atribuir um instante de captura não fornecido pelo endpoint JPEG.

## Stack e organização

Kotlin 1.9.24; Compose BOM 2024.12.01 (UI/runtime 1.7.6 e Material 3 1.3.1); compilador Compose 1.5.14; Activity Compose 1.9.3; Navigation Compose 2.8.5; Lifecycle 2.8.7; Room 2.6.1; KSP 1.9.24-1.0.20; OkHttp 4.12.0. JSON usa `org.json` da plataforma e imagens usam BitmapFactory/Compose Image. Coroutines/Flow são dependências transitivas de Lifecycle/Room.

Build: Gradle Wrapper 8.13, AGP 8.8.2, minSdk 26, compileSdk/targetSdk 35 e bytecode JVM 17. Desenvolvimento verificado no Android Studio Rabbit 2 / 2026.2.2 Patch 1, macOS ARM64 e emulador Android 17/API 37.

- `app/src/main/java/br/com/radarsolar/MainActivity.kt`: telas e navegação Compose.
- `SolarViewModel.kt`: ações, validações e UiState/StateFlow.
- `Data.kt`: repositório, HTTP/cache, senha, modelos e Room/DAO.
- `app/src/main/assets/encyclopedia.json`: dez artigos locais, cinco categorias, glossário, comparativo, histórico e fontes oficiais.
- `app/src/test/` e `app/src/androidTest/`: testes unitários, instrumentados e captura documental.
- `tools/check_catalog.py`: verificação estrutural do catálogo, sem dependências extras.
- `tools/package_delivery.py`: ZIP portável, cópias do PDF/APK e manifesto SHA-256.

## Contas e registros

Contas e eventos ficam no banco Room privado. A senha é armazenada como PBKDF2-HMAC-SHA256, com 210.000 iterações, salt único de 16 bytes e hash de 256 bits. Só o ID da conta é gravado como sessão em SharedPreferences. Não há senha em logs/preferências nem sincronização ou recuperação remota. O backup Android está desativado; o banco não tem criptografia adicional.

Cada evento guarda accountId, título, nota e o boletim original. A lista filtra pela conta. O índice único por conta/produto/emissão evita duplicatas. Edição, exclusão e notificações com o app fechado ficam fora desta etapa.

## Evidências e limites

Cinco testes unitários verificaram hash/salt e credenciais, escala explícita, previsão/cancelamento, parser/ordenação e UTC/busca. Os testes instrumentados verificaram isolamento/duplicatas Room, abertura e botões de retorno após rolagem. O teste documental demonstrou cadastro, login inválido/válido, gravação e consulta de um boletim real histórico, recriação de Activity e leitura da enciclopédia. Relatórios atuais ficam em `app/build/reports/`; o resumo sanitizado é distribuído em `docs/evidencias/`.

A captura no emulador encontrou falhas externas: os dois canais NASA mostraram indisponibilidade e o feed NOAA foi lido de um cache real histórico restrito ao teste. **Não foi comprovada consulta online bem-sucedida nessa sessão.** Não há exemplos artificiais no fluxo normal do APK. O autor confirmou que o aplicativo executou em seu dispositivo, mas não informou modelo/versão. Morte integral do processo, todos os tamanhos de fonte e uma matriz completa de falhas de rede ainda não foram testados.

## Fontes e créditos

- NOAA SWPC: https://services.swpc.noaa.gov/products/alerts.json
- Produto: https://www.spaceweather.gov/products/alerts-watches-and-warnings
- Escalas: https://www.spaceweather.gov/noaa-scales-explanation
- NASA SDO: https://sdo.gsfc.nasa.gov/data/
- JPEG: https://sdo.gsfc.nasa.gov/assets/img/latest/latest_1024_0171.jpg e https://sdo.gsfc.nasa.gov/assets/img/latest/latest_1024_0304.jpg
- Crédito das imagens solares: **NASA/SDO e equipe AIA**.
- INPE: https://www.gov.br/inpe/pt-br/area-conhecimento/engenharia-e-ciencias-espaciais/cgce/ciencia-espacial/clima-espacial

Identidade visual: PNGs fornecidos no projeto; a marca completa aparece em Cadastro/Login e o símbolo sem texto é usado no ícone, com margem de 24%. A autoria/origem da textura da marca fornecida não foi informada. Cada artigo inclui suas referências NASA, NOAA, INPE ou Hydro-Québec.

O enunciado acadêmico está na página 17 de “06 - Hooks e trabalho”, fornecido em ORIENTACOES. Esse material usa React Native; a entrega foi implementada em Kotlin/Compose conforme o prompt do Radar Solar. A aceitação da stack pela disciplina deve ser confirmada pelo autor. Instituição, turma e matrícula não foram informadas.
