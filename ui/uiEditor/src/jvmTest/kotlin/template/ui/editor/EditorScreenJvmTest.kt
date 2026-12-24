package template.ui.editor

import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import io.github.takahirom.roborazzi.captureRoboImage
import kotlin.test.Test

internal class EditorScreenJvmTest {
    @Test
    fun empty() =
        runComposeUiTest {
            setContent { EditorScreenEmptyPreview() }
            waitForIdle()
            onRoot().captureRoboImage()
        }

    @Test
    fun withElements() =
        runComposeUiTest {
            setContent { EditorScreenWithElementsPreview() }
            waitForIdle()
            onRoot().captureRoboImage()
        }
}
