package template.ui.player

import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import io.github.takahirom.roborazzi.captureRoboImage
import kotlin.test.Test

internal class PlayerScreenJvmTest {
    @Test
    fun loading() =
        runComposeUiTest {
            setContent { PlayerScreenLoadingPreview() }
            waitForIdle()
            onRoot().captureRoboImage()
        }

    @Test
    fun noDocument() =
        runComposeUiTest {
            setContent { PlayerScreenNoDocumentPreview() }
            waitForIdle()
            onRoot().captureRoboImage()
        }

    @Test
    fun hasDocument() =
        runComposeUiTest {
            setContent { PlayerScreenHasDocumentPreview() }
            waitForIdle()
            onRoot().captureRoboImage()
        }
}
