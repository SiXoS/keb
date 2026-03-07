package nu.keb.core.elements

import nu.keb.core.RenderContext
import org.w3c.dom.CanvasRenderingContext2D

fun <T> KNodeWithChildren<T>.kBox(modifiers: T? = null, init: (KBox.() -> Unit)?) {
    add(FunctionKElement { parent -> KBox(parent).apply { init?.invoke(this) } }, modifiers)
}

class KBox(parent: KNode) : AbstractSquareKNode(parent) {

    override fun doCalculateWidth(
        dimensions: Dimensions,
        twoDContext: CanvasRenderingContext2D,
    ): Double {
        return when (dimensions) {
            is WrapDimensions -> 0.0
            is MinDimensions -> 0.0
            is FillDimensions -> dimensions.size
        }
    }

    override fun doCalculateHeight(
        dimensions: Dimensions,
        twoDContext: CanvasRenderingContext2D,
    ): Double {
        return when (dimensions) {
            is WrapDimensions -> 0.0
            is MinDimensions -> 0.0
            is FillDimensions -> dimensions.size
        }
    }

    override fun doRender(renderContext: RenderContext, x: Double, y: Double, renderPhase: RenderPhase) {}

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