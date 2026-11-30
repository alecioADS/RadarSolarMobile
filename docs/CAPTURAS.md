# Evidências reais de execução

As imagens nesta pasta foram obtidas com `UiAutomation.takeScreenshot()` durante teste instrumentado no emulador Medium Phone API 37.0 / Android 17. São capturas reais do app compilado, não desenhos, montagens ou Previews Compose.

Para reproduzir:

```sh
./gradlew connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=br.com.radarsolar.DocumentationCaptureTest \
  -Pandroid.testInstrumentationRunnerArguments.additionalTestOutputDir=/sdcard/Android/media/br.com.radarsolar/evidencias
```

O teste usa uma conta de demonstração `@example.com` e copia para o cache privado um feed **real** NOAA, obtido em 30/11/2026 às 15:25:05 UTC, preservado em `app/src/androidTest/assets/noaa_historico_real.json`. Esse fixture só é distribuído no código dos testes, não no fluxo normal do aplicativo. Ele permite demonstrar o formulário e Salvos mesmo se a consulta ao vivo falhar. A interface identifica os dados em cache, com a data de consulta original; os boletins não representam uma condição atual confirmada.

A sessão de captura teve falhas de acesso externo: a NASA não retornou imagens nos canais 171 e 304 Å e a NOAA foi apresentada em cache histórico. As figuras desses canais mostram a falha real e a opção de tentar novamente. O relatório não afirma que as integrações online foram validadas nessa sessão.

A persistência documentada cobre recriação de Activity e leitura por uma nova conexão Room. Não equivale a teste de morte completa do processo. Os testes anteriores também verificaram isolamento entre contas, prevenção de duplicatas e retorno fixo da enciclopédia após rolar o índice e o artigo.

O Gradle exporta as imagens e os registros para `app/build/outputs/connected_android_test_additional_output/`. As capturas selecionadas e sanitizadas estão em `docs/evidencias/`.

Sem o argumento de exportação, o teste documental é ignorado; os demais testes instrumentados continuam disponíveis. Após testes instrumentados, reinstale o app de demonstração com `./gradlew installDebug`, pois o executor de testes pode remover os APKs ao finalizar.
