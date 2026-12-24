package template.ui.editor

interface DocumentBuilder {
    suspend fun build(config: LayoutConfig): ByteArray
}
