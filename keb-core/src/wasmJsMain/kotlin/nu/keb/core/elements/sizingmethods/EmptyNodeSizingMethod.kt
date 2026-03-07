package nu.keb.core.elements

import nu.keb.core.elements.sizingmethods.BlockSizingMethod
import nu.keb.core.elements.sizingmethods.Corner
import nu.keb.core.elements.sizingmethods.NodeSize
import org.w3c.dom.CanvasRenderingContext2D

class EmptyNodeSizingMethod(): BlockSizingMethod {

    val nodeSize = NodeSize()

    override fun getOverriddenWidth(): Dimensions? {
        return null
    }

    override fun getOverriddenHeight(): Dimensions? {
        return null
    }

    override fun calculateWidth(
        dimensions: Dimensions,
        twoDContext: CanvasRenderingContext2D,
    ): Double {
        return 0.0
    }

    override fun calculateHeight(
        dimensions: Dimensions,
        twoDContext: CanvasRenderingContext2D,
    ): Double {
        return 0.0
    }

    override fun getNodeSize(): NodeSize {
        return nodeSize
    }

    override fun recalculateSize() {

    }

    override fun mouseIsOver(x: Double, y: Double): Boolean {
        return false
    }

    override fun getCorner(corner: Corner): Pair<Double, Double> {
        return 0.0 to 0.0
    }
}