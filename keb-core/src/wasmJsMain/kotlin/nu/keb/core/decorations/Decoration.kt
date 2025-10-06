package nu.keb.core.decorations

import org.w3c.dom.CanvasRenderingContext2D

interface Decoration {

    fun render(x: Double, y: Double, width: Double, height: Double, twoDContext: CanvasRenderingContext2D)

}