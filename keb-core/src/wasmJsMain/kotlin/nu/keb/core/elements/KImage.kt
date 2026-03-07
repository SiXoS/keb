package nu.keb.core.elements

import nu.keb.core.RenderContext
import nu.keb.core.state.ReadableState
import nu.keb.core.state.SString
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.Image

fun <T> KNodeWithChildren<T>.kImage(modifiers: T? = null, imageSource: String, init: KImage.() -> Unit) {
    kImage(modifiers, SString(imageSource), init)
}

fun <T> KNodeWithChildren<T>.kImage(modifiers: T? = null, imageSource: ReadableState<String>, init: KImage.() -> Unit) {
    add(FunctionKElement { KImage(imageSource, it).apply { init.invoke(this) } }, modifiers)
}

class KImage(imageSource: ReadableState<String>, parent: KNode): AbstractSquareKNode(parent) {

    var imageWidth = 0
    var imageHeight = 0
    var image = Image()

    init {
        imageSource.listen {
            image = Image().apply {
                src = it
                addEventListener("load") {
                    imageWidth = width
                    imageHeight = height
                    dirty = true
                }
            }
        }
    }

    override fun doCalculateWidth(
        dimensions: Dimensions,
        twoDContext: CanvasRenderingContext2D,
    ): Double {
        return when (dimensions) {
            is WrapDimensions -> imageWidth.toDouble()
            is MinDimensions -> 0.0
            is FillDimensions -> dimensions.size
        }
    }

    override fun doCalculateHeight(
        dimensions: Dimensions,
        twoDContext: CanvasRenderingContext2D,
    ): Double {
        return when (dimensions) {
            is WrapDimensions -> imageHeight.toDouble()
            is MinDimensions -> 0.0
            is FillDimensions -> dimensions.size
        }
    }

    override fun doRender(
        renderContext: RenderContext,
        x: Double,
        y: Double,
        renderPhase: RenderPhase,
    ) {
        if (renderPhase == RenderPhase.CONTENT) {
            renderContext.canvasContext.drawImage(image, x, y, nodeSize().innerWidth, nodeSize().innerHeight)
        }
    }

    override fun handleHoverChildren(
        x: Double,
        y: Double,
        hoveringNodes: MutableList<KNode>,
    ): Boolean {
        return false
    }

    override fun handleHoverChildrenPoppers(
        x: Double,
        y: Double,
        hoveringNodes: MutableList<KNode>,
    ): Boolean {
        return false
    }
}