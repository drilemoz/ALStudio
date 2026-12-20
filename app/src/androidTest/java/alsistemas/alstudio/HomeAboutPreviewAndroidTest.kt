package alsistemas.alstudio

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNode
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** O Sobre oferece somente atualizações; atalhos da Home continuam no próprio painel. */
@RunWith(AndroidJUnit4::class)
class HomeAboutPreviewAndroidTest {
    @get:Rule val rule = createComposeRule()

    @Test fun homeAndAboutReuseVersionAndPrimaryActionsWithoutSideEffects() {
        var createCalls = 0
        var updatesCalls = 0
        rule.setContent {
            var route by remember { mutableStateOf("home") }
            MaterialTheme {
                if (route == "home") {
                    MainHome(emptyList(), onCreate = { createCalls++ },
                        onOpen = {}, onRename = {}, onDelete = {}, onDeleteAll = {},
                        onSettings = { route = "about" }, onTab = {})
                } else {
                    AboutScreen(back = { route = "home" }, onUpdates = { updatesCalls++ })
                }
            }
        }
        val version = "Versão ${AppReleaseNotes.VERSION_NAME} (${AppReleaseNotes.VERSION_CODE})"
        rule.onNodeWithText(version).assertExists()
        rule.onNodeWithText("Novo projeto").assertExists()
        rule.onNodeWithText("Animar fotos").assertDoesNotExist()
        rule.onNodeWithText("Estúdio de Cenas").assertDoesNotExist()
        rule.onNodeWithText("Ajustes").performClick()
        rule.onNodeWithText(version).assertExists()
        rule.onNodeWithText("Verificar atualizações").performClick()
        rule.onNodeWithText("Ver novidades").assertDoesNotExist()
        rule.onNodeWithText("Testar visual da Home").assertDoesNotExist()
        rule.runOnIdle {
            org.junit.Assert.assertEquals(0, createCalls)
            org.junit.Assert.assertEquals(1, updatesCalls)
        }
    }

    @Test fun homeScrollsToLastProjectWithoutDeletingOthers() {
        val projects = (1..18).map { VideoProject(id = "test-$it", title = "Projeto $it") }
        var opened: String? = null
        rule.setContent {
            MaterialTheme {
                MainHome(projects, onCreate = {}, onOpen = { opened = it.id },
                    onRename = {}, onDelete = {}, onDeleteAll = {}, onSettings = {}, onTab = {})
            }
        }
        rule.onNodeWithText("18 projetos").assertExists()
        rule.onNode(hasScrollAction()).performScrollToIndex(18)
        rule.onNodeWithText("Projeto 18").performClick()
        rule.runOnIdle { org.junit.Assert.assertEquals("test-18", opened) }
        rule.onNode(hasScrollAction()).performScrollToIndex(0)
        rule.onNodeWithText("18 projetos").assertExists()
    }

    @Test fun compactHomeKeepsIndividualNavigation() {
        val calls = IntArray(8)
        rule.setContent {
            MaterialTheme {
                HomePrimaryActions(
                    onCreate = { calls[0]++ }, onVoiceHub = { calls[1]++ },
                    onEditAudio = { calls[2]++ }, onQuickAudio = { calls[3]++ },
                    onQuickSplit = { calls[4]++ }, onNarrationMode = { calls[5]++ },
                    onCompilation = { calls[6]++ }, onMusicLibrary = { calls[7]++ })
            }
        }
        rule.onNodeWithText("Novo projeto").performClick()
        rule.onNodeWithText("Cancelar").performClick()
        rule.runOnIdle { org.junit.Assert.assertArrayEquals(IntArray(8), calls) }
        listOf("Edição de vídeo", "Compilação", "Vídeo narrado").forEach { mode ->
            rule.onNodeWithText("Novo projeto").performClick()
            rule.onNodeWithText(mode).performClick()
        }
        rule.onNodeWithText("Ver todas").performClick()
        listOf("Vozes", "Editar áudio", "Extrair áudio", "Músicas", "Dividir vídeo").forEach { label ->
            rule.onNode(hasText(label) and hasAnyAncestor(isDialog())).performScrollTo().performClick()
        }
        rule.onNodeWithText("Fechar").performClick()
        rule.runOnIdle { org.junit.Assert.assertArrayEquals(IntArray(8) { 1 }, calls) }
    }

    @Test fun returnRestoresMenuOfOriginAfterLeavingHome() {
        rule.setContent {
            var route by remember { mutableStateOf("home") }
            val homeState = rememberSaveableStateHolder()
            MaterialTheme {
                if (route == "home") homeState.SaveableStateProvider("home") {
                    HomePrimaryActions(onCreate = {}, onVoiceHub = { route = "voice" },
                        onQuickAudio = { route = "extract" })
                } else {
                    androidx.compose.material3.TextButton(onClick = { route = "home" }) {
                        androidx.compose.material3.Text("Retornar da ferramenta")
                    }
                }
            }
        }
        rule.onNodeWithText("Ver todas").performClick()
        rule.onNodeWithText("Extrair áudio").performClick()
        rule.onNodeWithText("Retornar da ferramenta").performClick()
        rule.onNodeWithText("Todas as ferramentas").assertExists()
        rule.onNode(hasText("Vozes") and hasAnyAncestor(isDialog())).performScrollTo().performClick()
        rule.onNodeWithText("Retornar da ferramenta").performClick()
        rule.onNodeWithText("Todas as ferramentas").assertExists()
        rule.onNodeWithText("Fechar").performClick()
        rule.onNodeWithText("Novo projeto").assertExists()
    }
}
