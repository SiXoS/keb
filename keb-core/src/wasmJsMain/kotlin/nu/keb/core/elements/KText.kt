package nu.keb.core.elements

import nu.keb.core.state.PrimitiveState
import nu.keb.core.state.ReadableState
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.TextMetrics

class KText private constructor(text: String, stateText: ReadableState<String>?, modifier: (KText.() -> Unit)?): KElement() {

    var text = text
        private set(value) {
            field = value
            dirty = true
        }
    private lateinit var textLines: List<Pair<String, TextMetrics>>

    constructor(text: String, modifier: (KText.() -> Unit)? = null): this(text, null, modifier)
    constructor(stateText: ReadableState<String>, modifier: (KText.() -> Unit)? = null): this(stateText.getValue(), stateText, modifier)

    init {
        modifier?.invoke(this)
        stateText?.listen {
            this.text = it
        }
    }

    override fun doCalculateWidth(dimensions: Dimensions, twoDContext: CanvasRenderingContext2D): Size {
        return when (dimensions) {
            is WrapDimensions -> {
                twoDContext.font = "50px serif"
                val size1 = twoDContext.measureText(text).width
                Size(size1)
            }
            is FillDimensions -> Size(dimensions.size)
        }
    }

    override fun doCalculateHeight(
        dimensions: Dimensions,
        twoDContext: CanvasRenderingContext2D,
    ): Size {
        return when (dimensions) {
            is WrapDimensions -> {
                twoDContext.font = "50px serif"
                val fullWidth = twoDContext.measureText(text)
                val height = if (fullWidth.width < width.size) {
                    textLines = listOf(text to fullWidth)
                    Size(fullWidth.fontBoundingBoxAscent + fullWidth.fontBoundingBoxDescent)
                } else {
                    var tokens = text.split(" ").toMutableList()
                    val approximateParts = fullWidth.width/width.size
                    val numTokensToStart = (tokens.size/approximateParts).toInt()
                    val lines = ArrayList<Pair<String, TextMetrics>>()
                    var height = 0.0
                    while (tokens.isNotEmpty()) {
                        val split = slice(tokens, numTokensToStart)
                        val textToTry = split.first
                        tokens = split.second
                        var attempt = twoDContext.measureText(textToTry.joinToString(" "))
                        while (attempt.width < width.size && tokens.isNotEmpty()) {
                            textToTry.add(tokens.removeAt(0))
                            attempt = twoDContext.measureText(textToTry.joinToString(" "))
                        }
                        while (attempt.width > width.size && textToTry.isNotEmpty()) {
                            tokens.add(0, textToTry.removeLast())
                            attempt = twoDContext.measureText(textToTry.joinToString(" "))
                        }
                        if (textToTry.isEmpty()) {
                            textToTry.add(tokens.removeFirst())
                            attempt = twoDContext.measureText(textToTry[0])
                        }
                        height += attempt.fontBoundingBoxAscent + attempt.fontBoundingBoxDescent
                        lines.add(textToTry.joinToString(" ") to attempt)
                    }
                    textLines = lines
                    Size(height)
                }
                println("height ${height.size}")
                height
            }
            is FillDimensions -> {
                val fullWidth = twoDContext.measureText(text)
                textLines = listOf(text to fullWidth)
                Size(dimensions.size)
            }
        }
    }

    fun <T> slice(list: MutableList<T>, index: Int): Pair<MutableList<T>, MutableList<T>> {
        if (index >= list.size) {
            return Pair(list.toMutableList(), mutableListOf())
        } else {
            return Pair(list.subList(0, index).toMutableList(), list.subList(index, list.size).toMutableList())
        }
    }

    @OptIn(ExperimentalWasmJsInterop::class)
    override fun doRender(twoDContext: CanvasRenderingContext2D, x: Double, y: Double): Size {
        twoDContext.font = "50px serif"
        val gradient = twoDContext.createLinearGradient(0.0, 0.0, 10.0, 10.0)
        gradient.addColorStop(0.0, "black")
        twoDContext.fillStyle = gradient
        var newY = y
        for ((text, metrics) in textLines) {
            twoDContext.fillText(text, x, newY + metrics.fontBoundingBoxAscent)
            newY += metrics.fontBoundingBoxAscent + metrics.fontBoundingBoxDescent
        }
        return width
    }

    override fun doAfterCalculateSize() {}
}