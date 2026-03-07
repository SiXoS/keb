package nu.keb.core.elements

import nu.keb.core.Kontext
import nu.keb.core.RenderContext
import nu.keb.core.elements.sizingmethods.BlockSizingMethod
import nu.keb.core.elements.sizingmethods.Corner
import nu.keb.core.elements.sizingmethods.SizingMethod
import org.w3c.dom.CanvasRenderingContext2D

class KRootNode(kontext: Kontext): KNode(kontext, EmptyNodeSizingMethod()), SizingMethod {

    lateinit var node: AbstractSquareKNode
    var width: Double = 0.0
    var height: Double = 0.0

    override fun mouseIsOver(x: Double, y: Double): Boolean {
        return true
    }

    override fun getCorner(corner: Corner): Pair<Double, Double> {
        throw UnsupportedOperationException("Root node has no corners")
    }

    fun calculateSize(twoDContext: CanvasRenderingContext2D, width: Int, height: Int) {
        val sizing = node.sizing(BlockSizingMethod::class)
        sizingMethod = sizing
        sizing.calculateWidth(FillDimensions(width.toDouble()), twoDContext)
        sizing.calculateHeight(FillDimensions(height.toDouble()), twoDContext)
        this.width = sizing.getNodeSize().width
        this.height = sizing.getNodeSize().height
    }

    override fun render(renderContext: RenderContext, x: Double, y: Double, renderPhase: RenderPhase) {
        node.render(renderContext, x, y, renderPhase)
    }

    override fun handleHoverPoppers(
        x: Double,
        y: Double,
        hoveringNodes: MutableList<KNode>,
    ): Boolean {
        return node.handleHoverPoppers(x, y, hoveringNodes)
    }

    override fun doHandleHoverChildren(
        x: Double,
        y: Double,
        hoveringNodes: MutableList<KNode>,
    ): Boolean {
        return node.handleHoverChildren(x, y, hoveringNodes)
    }

    override fun handleHoverChildrenPoppers(
        x: Double,
        y: Double,
        hoveringNodes: MutableList<KNode>,
    ): Boolean {
        return node.handleHoverChildren(x, y, hoveringNodes)
    }

    override fun recalculateSize() {}
}