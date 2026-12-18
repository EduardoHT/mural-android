package br.com.mural.app

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import java.io.File
import org.junit.Rule
import org.junit.Test

class MuralFlowTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun activitySurvivesRecreationAndStatusChanges() {
        val title = "Atividade de teste " + System.currentTimeMillis()
        compose.waitUntil(10000) {
            compose.onAllNodesWithText("Nenhuma atividade. Use + Atividade para começar.").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("+ Atividade").performClick()
        compose.onNodeWithTag("task-title").performTextInput(title)
        compose.onNodeWithTag("task-project").performScrollTo().performTextInput("Projeto de teste")
        compose.onNodeWithTag("task-due").performScrollTo().performTextInput("2027-01-15")
        compose.onNodeWithText("Salvar").performClick()
        compose.waitUntil(10000) {
            compose.onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty()
        }
        compose.activityRule.scenario.recreate()
        compose.waitUntil(10000) {
            compose.onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Iniciar").performClick()
        compose.waitUntil(10000) {
            compose.onAllNodes(hasText("Concluir") and isEnabled()).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Concluir").performClick()
        compose.waitUntil(10000) {
            compose.onAllNodesWithText("Concluída").fetchSemanticsNodes().isNotEmpty()
        }
        val screenshot = File(compose.activity.getExternalFilesDir(null), "mural-test.png")
        screenshot.outputStream().use { output ->
            check(compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, output))
        }
    }
}
