package br.com.radarsolar

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class KnowledgeNavigationTest {
    @get:Rule val compose = createComposeRule()

    @Test fun backRemainsVisibleAfterScrollingArticle() {
        var backClicks = 0
        compose.setContent {
            MaterialTheme {
                KnowledgePage("Artigo de teste", "Voltar ao índice", { backClicks++ }, "article") {
                    repeat(50) { Text("Parágrafo $it de um artigo longo para testar a leitura.") }
                    Text("Fim do artigo de teste")
                }
            }
        }
        compose.onNodeWithText("Fim do artigo de teste").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Voltar ao índice").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(1, backClicks) }
    }

    @Test fun indexHasVisibleReturnToHome() {
        var backClicks = 0
        compose.setContent {
            MaterialTheme {
                KnowledgePage("Enciclopédia solar", "Voltar ao início", { backClicks++ }, "index") {
                    repeat(50) { Text("Artigo $it") }
                    Text("Fim do índice de teste")
                }
            }
        }
        compose.onNodeWithText("Fim do índice de teste").performScrollTo()
        compose.onNodeWithText("Voltar ao início").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(1, backClicks) }
    }
}
