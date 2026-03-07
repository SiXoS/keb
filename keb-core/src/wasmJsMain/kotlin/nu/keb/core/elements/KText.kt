package nu.keb.core.elements

import nu.keb.core.RenderContext
import nu.keb.core.state.ReadableState
import org.w3c.dom.CanvasGradient
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.TextMetrics

fun <T> KNodeWithChildren<T>.kText(text: String, modifiers: T? = null, init: (KText.() -> Unit)? = null) {
    add(FunctionKElement { parent ->
        KText(text, null, parent).apply { init?.invoke(this) }
    }, modifiers)
}

fun <T> KNodeWithChildren<T>.kText(
    stateText: ReadableState<String>,
    modifiers: T? = null,
    init: (KText.() -> Unit)? = null,
) {
    add(
        FunctionKElement { parent ->
            KText(stateText.getValue(), stateText, parent).apply { init?.invoke(this) }
        },
        modifiers
    )
}

fun TextMetrics.height() = this.fontBoundingBoxAscent + this.fontBoundingBoxDescent

fun TextMetrics.toContentNode(text: String, x: Double, y: Double) = TextContentNode(x, y, width, height(), this.fontBoundingBoxAscent, text)

class TextContentNode(val offsetX: Double, val offsetY: Double, val width: Double, val height: Double, val fontAscent: Double, val text: String)
class PartsDimensions(
    val contentNodes: List<TextContentNode>,
    val emptyFirstLine: Boolean,
)

class KText(text: String, stateText: ReadableState<String>?, parent: KNode) :
    AbstractInlineKNode(parent) {

    var text = text
        private set(value) {
            field = value
            dirty = true
        }
    private var isEmptyFirstLine = false

    var contentNodes = listOf<TextContentNode>()

    init {
        stateText?.listen {
            this.text = it
        }
    }

    override fun doCalculateFlowDimensions(
        twoDContext: CanvasRenderingContext2D,
        firstLineWidth: Double,
        fullWidth: Double,
    ): FlowNodeDimensions {
        val flowDimensions = calculateFlowDimensionParts(twoDContext, firstLineWidth, fullWidth)
        var middlePart = flowDimensions.contentNodes.dropLast(1)
        if (!flowDimensions.emptyFirstLine) {
            middlePart = middlePart.drop(1)
        }
        contentNodes = flowDimensions.contentNodes
        return FlowNodeDimensions(
            if (flowDimensions.emptyFirstLine) {
                null
            } else {
                flowDimensions.contentNodes.firstOrNull()?.height ?: 0.0
            },
            if (flowDimensions.emptyFirstLine || flowDimensions.contentNodes.size > 1) {
                fullWidth - (flowDimensions.contentNodes.lastOrNull()?.width ?: 0.0)
            } else {
                firstLineWidth - (flowDimensions.contentNodes.lastOrNull()?.width ?: 0.0)
            },
            middlePart.sumOf { it.height },
            flowDimensions.contentNodes.lastOrNull()?.height ?: 0.0,
            flowDimensions.contentNodes.lastOrNull()?.width ?: 0.0,
            flowDimensions.contentNodes.size > 1,
            flowDimensions.contentNodes.firstOrNull()?.offsetX ?: (fullWidth - firstLineWidth)
        )
    }

    fun calculateFlowDimensionParts(
        twoDContext: CanvasRenderingContext2D,
        firstLineWidth: Double,
        fullWidth: Double,
    ): PartsDimensions {
        twoDContext.font = parameters.font.toFontCssString()
        if (text.isEmpty()) {
            return PartsDimensions(emptyList(), false)
        }

        val fullTextWidth = twoDContext.measureText(text)
        if (fullTextWidth.width < firstLineWidth) {
            return PartsDimensions(
                listOf(
                    TextContentNode(
                        fullWidth - firstLineWidth,
                        0.0,
                        fullTextWidth.width,
                        fullTextWidth.fontBoundingBoxAscent + fullTextWidth.fontBoundingBoxDescent,
                        fullTextWidth.fontBoundingBoxAscent,
                        text
                    )
                ),
                false,
            )
        }

        var tokens = text.split(" ").toMutableList()
        val approximateParts = fullTextWidth.width / fullWidth
        val numTokensToStart = (tokens.size / approximateParts).toInt()
        var widthToCheck = firstLineWidth
        var isContinuationLine = firstLineWidth != fullWidth
        var offsetX = fullWidth - firstLineWidth
        var offsetY = 0.0
        val contentNodes = ArrayList<TextContentNode>()
        while (tokens.isNotEmpty()) {
            val split = slice(tokens, numTokensToStart)
            val textToTry = split.first
            tokens = split.second
            var attempt = twoDContext.measureText(textToTry.joinToString(" "))
            while (attempt.width < widthToCheck && tokens.isNotEmpty()) {
                textToTry.add(tokens.removeAt(0))
                attempt = twoDContext.measureText(textToTry.joinToString(" "))
            }
            while (attempt.width > widthToCheck && textToTry.isNotEmpty()) {
                tokens.add(0, textToTry.removeLast())
                attempt = twoDContext.measureText(textToTry.joinToString(" "))
            }
            if (textToTry.isEmpty() && isContinuationLine) {
                isEmptyFirstLine = true
            } else {
                if (textToTry.isEmpty()) {
                    textToTry.add(tokens.removeFirst())
                    attempt = twoDContext.measureText(textToTry[0])
                }
                val contentNode = attempt.toContentNode(textToTry.joinToString(" "), offsetX, offsetY)
                contentNodes.add(contentNode)
                offsetY += contentNode.height
            }
            widthToCheck = fullWidth
            offsetX = 0.0
            isContinuationLine = false
        }
        return PartsDimensions(
            contentNodes,
            isEmptyFirstLine,
        )
    }

    fun <T> slice(list: MutableList<T>, index: Int): Pair<MutableList<T>, MutableList<T>> {
        return if (index >= list.size) {
            Pair(list.toMutableList(), mutableListOf())
        } else {
            Pair(list.subList(0, index).toMutableList(), list.subList(index, list.size).toMutableList())
        }
    }

    override fun doCalculateMinWidth(twoDContext: CanvasRenderingContext2D): Double {
        TODO("Not yet implemented")
    }

    @OptIn(ExperimentalWasmJsInterop::class)
    fun renderContentNode(renderContext: RenderContext, x: Double, y: Double, contentNode: TextContentNode) {
        val fontStr = parameters.font.toFontCssString()
        renderContext.canvasContext.font = fontStr
        renderContext.canvasContext.fillStyle = parameters.font.toCssColorString().toJsString()
        renderContext.canvasContext.fillText(contentNode.text, x + contentNode.offsetX, y + contentNode.offsetY + contentNode.fontAscent)
    }

    override fun handleHoverPoppers(
        x: Double,
        y: Double,
        hoveringNodes: MutableList<KNode>,
    ): Boolean {
        return false
    }

    override fun render(
        renderContext: RenderContext,
        x: Double,
        y: Double,
        renderPhase: RenderPhase,
    ) {
        if (renderPhase == RenderPhase.CONTENT) {
            val twoDContext = renderContext.canvasContext
            contentNodes.forEach { node ->
                (renderContext.background ?: parameters.background).render(
                    x + node.offsetX,
                    y + node.offsetY,
                    node.width,
                    node.height,
                    null,
                    null,
                    twoDContext
                )
                twoDContext.save()
                twoDContext.beginPath()
                twoDContext.rect(x + node.offsetX, y + node.offsetY, node.width, node.height)
                twoDContext.clip()
                renderContentNode(renderContext, x, y, node)
                twoDContext.restore()
            }
        }
    }

    private fun grad(color: String, twoDContext: CanvasRenderingContext2D): CanvasGradient {
        val grad = twoDContext.createLinearGradient(0.0, 0.0, 1.0, 1.0)
        grad.addColorStop(0.0, color)
        return grad
    }

    override fun doHandleHoverChildren(
        x: Double,
        y: Double,
        hoveringNodes: MutableList<KNode>,
    ): Boolean {
        return false
    }

    override fun handleHoverChildrenPoppers(x: Double, y: Double, hoveringNodes: MutableList<KNode>): Boolean {
        return false
    }
}