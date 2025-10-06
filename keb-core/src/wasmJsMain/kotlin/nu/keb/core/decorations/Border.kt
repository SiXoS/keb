package nu.keb.core.decorations

import org.w3c.dom.CanvasRenderingContext2D

class Border(
    private val topSize: Double,
    private val rightSize: Double,
    private val bottomSize: Double,
    private val leftSize: Double,
    val color: String,
): Decoration {
    @OptIn(ExperimentalWasmJsInterop::class)
    override fun render(
        x: Double,
        y: Double,
        width: Double,
        height: Double,
        twoDContext: CanvasRenderingContext2D,
    ) {
        val gradient = twoDContext.createLinearGradient(0.0, 0.0, 1.0, 1.0)
        gradient.addColorStop(0.0, color)
        twoDContext.fillStyle = gradient

        twoDContext.fillRect(x, y, width, topSize)
        twoDContext.fillRect(x + width - rightSize, y, rightSize, height)
        twoDContext.fillRect(x, y + height - bottomSize, width, bottomSize)
        twoDContext.fillRect(x, y, leftSize, height)

    }
}