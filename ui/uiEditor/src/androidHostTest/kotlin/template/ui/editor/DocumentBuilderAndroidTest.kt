package template.ui.editor

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.remote.player.compose.RemoteDocumentPlayer
import androidx.compose.remote.player.core.RemoteDocument
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test

@GraphicsMode(GraphicsMode.Mode.NATIVE)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = RobolectricDeviceQualifiers.SmallPhone)
internal class DocumentBuilderAndroidTest {
    private val builder = DocumentBuilderAndroid(ApplicationProvider.getApplicationContext())

    @Test
    fun empty() = runComposeUiTest { captureDocument(LayoutConfig()) }

    @Test
    fun withElements() = runComposeUiTest { captureDocument(config) }

    @Test
    fun scrollable() = runComposeUiTest { captureDocument(config.copy(scrollable = true, padding = 8)) }

    @SuppressLint("RestrictedApi")
    private suspend fun ComposeUiTest.captureDocument(config: LayoutConfig) {
        val bytes = builder.build(config)
        setContent {
            val document = remember { RemoteDocument(bytes) }
            RemoteDocumentPlayer(
                document = document.document,
                documentWidth = document.width,
                documentHeight = document.height,
                modifier = Modifier.fillMaxSize(),
                onAction = { _, _ -> },
            )
        }
        waitForIdle()
        onRoot().captureRoboImage()
    }

    private val config =
        LayoutConfig(
            elements =
                listOf(
                    ElementConfig(type = "text", text = "Title", fontSize = 24),
                    ElementConfig(type = "spacer", height = 8),
                    ElementConfig(type = "button", text = "Go", borderColor = "#000000", borderWidth = 2),
                    ElementConfig(type = "divider"),
                    ElementConfig(
                        type = "card",
                        align = "start",
                        actionName = "card",
                        borderColor = "#6200EA",
                        borderWidth = 1,
                        children =
                            listOf(
                                ElementConfig(type = "text", text = "Card title", fontSize = 18),
                                ElementConfig(type = "text", text = "Inside", color = "#666666", paddingV = 4),
                            ),
                    ),
                    ElementConfig(type = "spacer", height = 8),
                    ElementConfig(
                        type = "row",
                        children =
                            listOf(
                                ElementConfig(type = "button", text = "A"),
                                ElementConfig(type = "hspacer", width = 8),
                                ElementConfig(type = "button", text = "B", color = "#03DAC5", textColor = "#000000"),
                            ),
                    ),
                ),
        )
}
