package nu.keb.core

import nu.keb.core.elements.decorations.Background
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.HTMLDivElement

data class RenderContext(
    val canvasContext: CanvasRenderingContext2D,
    val htmlElementsParent: HTMLDivElement,
    val dt: Double,
    val background: Background? = null,
)
