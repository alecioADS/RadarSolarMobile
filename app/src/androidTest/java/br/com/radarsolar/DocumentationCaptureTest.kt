package br.com.radarsolar

import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.File
import org.json.JSONObject

/** Capturas reais da interface no emulador; usa uma conta local só para demonstração. */
class DocumentationCaptureTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val evidence = mutableListOf<String>()
    private val output by lazy {
        File(InstrumentationRegistry.getArguments().getString("additionalTestOutputDir")
            ?: error("Defina additionalTestOutputDir para exportar as evidências")).apply { mkdirs() }
    }
    private fun visible(text: String) = compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    private fun waitFor(text: String, millis: Long = 20_000) {
        compose.waitUntil(millis) { visible(text) }
    }
    private fun click(text: String) {
        val node=compose.onAllNodesWithText(text).onFirst()
        runCatching { node.performScrollTo() }
        node.performClick()
        compose.waitForIdle()
    }
    private fun field(label: String, value: String) {
        compose.onNode(hasSetTextAction() and hasText(label)).performScrollTo().performTextReplacement(value)
        closeSoftKeyboard()
        compose.waitForIdle()
    }
    private fun capture(name: String) {
        compose.waitForIdle()
        Thread.sleep(600) // Aguarda o frame efetivamente apresentado antes da captura do sistema.
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        val bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
            ?: error("Não foi possível capturar a tela do emulador")
        File(output,"$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) }
        bitmap.recycle()
        evidence += name
        File(output,"capturas.txt").writeText(evidence.joinToString("\n"))
    }
    @Test fun captureRealApplicationFlow() {
        org.junit.Assume.assumeTrue("Captura documental exige diretório de exportação", InstrumentationRegistry.getArguments().getString("additionalTestOutputDir") != null)
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val repo=SolarRepository(context)
        val fixture=JSONObject(InstrumentationRegistry.getInstrumentation().context.assets.open("noaa_historico_real.json").bufferedReader().use { it.readText() })
        File(context.filesDir,"bulletins.json").writeText(fixture.toString())
        File(output,"origem_boletins.txt").writeText("Boletins reais NOAA preservados em cache histórico para demonstração. Fonte: ${fixture.getString("source")}. Consulta original: ${fixture.getString("time")}. Fixture exclusiva de androidTest, fora do fluxo normal.")
        runBlocking { repo.setSession(0) }
        compose.activityRule.scenario.recreate()
        waitFor("Criar uma conta")
        capture("02_login")
        click("Criar uma conta")
        val email="demonstracao.${System.currentTimeMillis()}@example.com"
        field("Nome","Conta de demonstração")
        field("E-mail",email)
        field("Senha","SolarDemo2026!")
        field("Confirmar senha","SolarDemo2026!")
        compose.onNodeWithText("Crie sua conta").performScrollTo()
        capture("01_cadastro")
        click("Cadastrar")
        waitFor("Cadastro concluído. Entre com sua conta.")
        field("E-mail",email)
        field("Senha","senha-incorreta")
        click("Entrar")
        waitFor("E-mail ou senha incorretos.")
        capture("10_login_invalido")
        field("Senha","SolarDemo2026!")
        click("Entrar")
        waitFor("Olá, Conta de demonstração")
        compose.waitUntil(50_000) { visible("Atualizar boletins") &&
            (compose.onAllNodesWithText("Consultado",substring=true).fetchSemanticsNodes().isNotEmpty() || compose.onAllNodesWithText("Cache •",substring=true).fetchSemanticsNodes().isNotEmpty() || visible("Boletins indisponíveis. Verifique a conexão e tente novamente.")) }
        capture("03_inicio")
        click("Sol")
        compose.waitUntil(50_000) { visible("Imagem da fonte oficial") || visible("Imagem em cache") || visible("Imagem indisponível. Verifique a conexão e tente novamente.") }
        capture("04_sol_171")
        click("304 Å")
        compose.waitUntil(50_000) { visible("Imagem da fonte oficial") || visible("Imagem em cache") || visible("Imagem indisponível. Verifique a conexão e tente novamente.") }
        capture("04b_sol_304")
        click("Alertas")
        compose.waitUntil(50_000) { visible("Salvar evento") || visible("Boletins indisponíveis. Verifique a conexão e tente novamente.") || visible("Nenhum boletim disponível nesta consulta.") }
        capture("05_alertas")
        if (visible("Salvar evento")) {
            click("Ler boletim original (inglês)")
            capture("05b_boletim_original")
            click("Salvar evento")
            waitFor("Registrar evento")
            field("Título do evento","Observação de boletim NOAA")
            field("Sua anotação","Registro acadêmico: observar a emissão e a validade do boletim; não interpretar como condição atual confirmada.")
            compose.onNodeWithText("Registrar evento").performScrollTo()
            capture("06_registrar_evento")
            click("Salvar no meu diário")
            waitFor("Seu diário solar • Disponível offline")
            capture("07_salvos")
            compose.activityRule.scenario.recreate()
            waitFor("Observação de boletim NOAA")
            val reopened=SolarRepository(context)
            runBlocking { assertTrue(reopened.dao.events(reopened.session()).first().any { it.title=="Observação de boletim NOAA" }) }
            reopened.db.close()
            capture("11_persistencia_apos_reabrir")
        } else {
            File(output,"limitacoes_rede.txt").writeText("Feed NOAA indisponível durante o teste. Não foi possível capturar o registro e a lista preenchida sem usar dados artificiais.")
        }
        click("Início")
        click("Explorar enciclopédia")
        field("Buscar termos, siglas e títulos","CME")
        compose.onNodeWithText("Enciclopédia solar").performScrollTo()
        capture("08_enciclopedia_busca")
        field("Buscar termos, siglas e títulos","Uma nuvem em expansão")
        click("Ler artigo →")
        waitFor("Voltar ao índice")
        capture("09_artigo_cme")
        click("Voltar ao índice")
        click("Voltar ao início")
        waitFor("Olá, Conta de demonstração")
        File(output,"limitacoes_rede.txt").writeText("Imagens NASA: ver as capturas reais de erro se a consulta remota falhar. Boletins: rede ou cache histórico real, explicitamente identificado pela interface. Teste sem simulação de resposta operacional atual.")
        File(output,"validacao_fluxo.txt").writeText("Cadastro, senha inválida, login, navegação, retorno da enciclopédia e capturas concluídos. Persistência do evento conferida quando o feed respondeu. Horários das capturas pertencem ao emulador.")
        repo.db.close()
    }
}
