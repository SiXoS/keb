package nu.keb.core.decorations

import org.w3c.dom.CanvasGradient
import org.w3c.dom.CanvasRenderingContext2D

class Background(var color: String): Decoration {

    private var gradient: CanvasGradient? = null

    @OptIn(ExperimentalWasmJsInterop::class)
    override fun render(x: Double, y: Double, width: Double, height: Double, twoDContext: CanvasRenderingContext2D) {
        if (gradient == null) {
            gradient = twoDContext.createLinearGradient(x, y, x+width, y+height)
            gradient?.addColorStop(0.0, color)
        }
        twoDContext.fillStyle = gradient
        twoDContext.fillRect(x, y, width, height)
    }
}