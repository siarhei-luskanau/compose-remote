package template.ui.editor

import android.content.Context
import androidx.compose.remote.creation.compose.action.hostAction
import androidx.compose.remote.creation.compose.capture.RemoteCreationDisplayInfo
import androidx.compose.remote.creation.compose.capture.captureSingleRemoteDocument
import androidx.compose.remote.creation.compose.layout.RemoteAlignment
import androidx.compose.remote.creation.compose.layout.RemoteArrangement
import androidx.compose.remote.creation.compose.layout.RemoteBox
import androidx.compose.remote.creation.compose.layout.RemoteColumn
import androidx.compose.remote.creation.compose.layout.RemoteComposable
import androidx.compose.remote.creation.compose.layout.RemoteRow
import androidx.compose.remote.creation.compose.layout.RemoteText
import androidx.compose.remote.creation.compose.modifier.RemoteModifier
import androidx.compose.remote.creation.compose.modifier.background
import androidx.compose.remote.creation.compose.modifier.border
import androidx.compose.remote.creation.compose.modifier.clickable
import androidx.compose.remote.creation.compose.modifier.clip
import androidx.compose.remote.creation.compose.modifier.fillMaxSize
import androidx.compose.remote.creation.compose.modifier.fillMaxWidth
import androidx.compose.remote.creation.compose.modifier.height
import androidx.compose.remote.creation.compose.modifier.padding
import androidx.compose.remote.creation.compose.modifier.rememberRemoteScrollState
import androidx.compose.remote.creation.compose.modifier.verticalScroll
import androidx.compose.remote.creation.compose.modifier.width
import androidx.compose.remote.creation.compose.shapes.RemoteRoundedCornerShape
import androidx.compose.remote.creation.compose.state.RemoteColor
import androidx.compose.remote.creation.compose.state.rdp
import androidx.compose.remote.creation.compose.state.rs
import androidx.compose.remote.creation.compose.state.rsp
import androidx.compose.remote.creation.compose.text.RemoteFontWeight
import androidx.compose.remote.creation.compose.text.RemoteTextAlign
import androidx.compose.runtime.Composable
import org.koin.core.annotation.Provided
import org.koin.core.annotation.Single

@Single
internal class DocumentBuilderAndroid(
    @Provided private val context: Context,
) : DocumentBuilder {
    override suspend fun build(config: LayoutConfig): ByteArray =
        captureSingleRemoteDocument(
            context = context,
            creationDisplayInfo =
                RemoteCreationDisplayInfo(
                    width = DOC_WIDTH_DP * DENSITY_DPI / BASELINE_DPI,
                    height = DOC_HEIGHT_DP * DENSITY_DPI / BASELINE_DPI,
                    densityDpi = DENSITY_DPI,
                ),
        ) {
            EditorDocument(config)
        }.bytes

    companion object {
        private const val DOC_WIDTH_DP = 400
        private const val DOC_HEIGHT_DP = 800
        private const val DENSITY_DPI = 420
        private const val BASELINE_DPI = 160
    }
}

@RemoteComposable
@Composable
private fun EditorDocument(config: LayoutConfig) {
    val rootModifier =
        RemoteModifier
            .fillMaxSize()
            .background(color(config.backgroundColor))
            .let { if (config.scrollable) it.verticalScroll(rememberRemoteScrollState()) else it }
            .padding((config.padding ?: 24).rdp)

    RemoteColumn(
        modifier = rootModifier,
        verticalArrangement = if (config.scrollable) RemoteArrangement.Top else RemoteArrangement.Center,
        horizontalAlignment = RemoteAlignment.CenterHorizontally,
    ) {
        config.elements.forEach { Element(it, insideRow = false) }
    }
}

@RemoteComposable
@Composable
private fun Element(
    el: ElementConfig,
    insideRow: Boolean,
) {
    when (el.type) {
        "text" -> TextElement(el)
        "button" -> ButtonElement(el, fillWidth = !insideRow)
        "spacer" -> RemoteBox(RemoteModifier.height((el.height ?: 16).rdp))
        "hspacer" -> RemoteBox(RemoteModifier.width((el.width ?: 16).rdp))
        "divider" -> DividerElement(el)
        "card" -> CardElement(el)
        "row" -> RowElement(el)
    }
}

@RemoteComposable
@Composable
private fun TextElement(el: ElementConfig) {
    val padH = el.paddingH ?: 0
    val padV = el.paddingV ?: 0
    RemoteText(
        text = (el.text ?: "").rs,
        modifier = if (padH > 0 || padV > 0) RemoteModifier.padding(horizontal = padH.rdp, vertical = padV.rdp) else RemoteModifier,
        color = color(el.color ?: "#000000"),
        fontSize = (el.fontSize ?: 16).rsp,
        fontWeight = RemoteFontWeight.W400,
        textAlign = RemoteTextAlign.Start,
    )
}

@RemoteComposable
@Composable
private fun ButtonElement(
    el: ElementConfig,
    fillWidth: Boolean,
) {
    val shape = RemoteRoundedCornerShape((el.cornerRadius ?: 24).rdp)
    val bgColor = el.color ?: "#6200EA"
    val borderWidth = el.borderWidth ?: 0
    val borderColor = if (el.borderColor != null && borderWidth > 0) el.borderColor else bgColor
    val actionName = el.actionName ?: el.id.ifEmpty { el.text ?: "button" }

    val modifier =
        (if (fillWidth) RemoteModifier.fillMaxWidth() else RemoteModifier)
            .clip(shape)
            .background(color(bgColor))
            .border(borderWidth.coerceAtLeast(1).rdp, color(borderColor), shape)
            .clickable(hostAction(actionName.rs))
            .padding(horizontal = (el.paddingH ?: 32).rdp, vertical = (el.paddingV ?: 14).rdp)

    RemoteBox(modifier = modifier, contentAlignment = RemoteAlignment.Center) {
        RemoteText(
            text = (el.text ?: "Button").rs,
            color = color(el.textColor ?: "#FFFFFF"),
            fontSize = (el.fontSize ?: 16).rsp,
            fontWeight = RemoteFontWeight.W600,
            textAlign = RemoteTextAlign.Center,
        )
    }
}

@RemoteComposable
@Composable
private fun DividerElement(el: ElementConfig) {
    RemoteBox(
        RemoteModifier
            .fillMaxWidth()
            .height((el.height ?: 1).rdp)
            .background(color(el.color ?: "#CCCCCC"))
            .padding(vertical = 8.rdp),
    )
}

@RemoteComposable
@Composable
private fun CardElement(el: ElementConfig) {
    val radius = el.cornerRadius ?: 16
    val shape = RemoteRoundedCornerShape(radius.rdp)
    val borderWidth = el.borderWidth ?: 0
    val borderColor = el.borderColor
    val padH = el.paddingH ?: 16
    val padV = el.paddingV ?: 16
    val alignment =
        when (el.align) {
            "start" -> RemoteAlignment.Start
            "end" -> RemoteAlignment.End
            else -> RemoteAlignment.CenterHorizontally
        }

    var modifier = RemoteModifier.fillMaxWidth()
    if (borderColor != null && borderWidth > 0) modifier = modifier.border(borderWidth.rdp, color(borderColor), shape)
    if (radius > 0) modifier = modifier.clip(shape)
    modifier = modifier.background(color(el.color ?: "#FFFFFF"))
    el.actionName?.let { modifier = modifier.clickable(hostAction(it.rs)) }
    if (padH > 0 || padV > 0) modifier = modifier.padding(horizontal = padH.rdp, vertical = padV.rdp)

    RemoteBox(modifier = modifier) {
        RemoteColumn(
            modifier = RemoteModifier.fillMaxWidth(),
            verticalArrangement = RemoteArrangement.Top,
            horizontalAlignment = alignment,
        ) {
            el.children?.forEach { Element(it, insideRow = false) }
        }
    }
}

@RemoteComposable
@Composable
private fun RowElement(el: ElementConfig) {
    RemoteRow(
        modifier = RemoteModifier.fillMaxWidth().padding(vertical = 4.rdp),
        horizontalArrangement = RemoteArrangement.SpaceEvenly,
        verticalAlignment = RemoteAlignment.CenterVertically,
    ) {
        el.children?.forEach { Element(it, insideRow = true) }
    }
}

private fun color(hex: String): RemoteColor = RemoteColor(parseArgb(hex))

private fun parseArgb(hex: String): Int {
    val clean = hex.trimStart('#')
    return when (clean.length) {
        6 -> (0xFF000000L or clean.toLong(16)).toInt()
        8 -> clean.toLong(16).toInt()
        else -> 0xFF000000.toInt()
    }
}
