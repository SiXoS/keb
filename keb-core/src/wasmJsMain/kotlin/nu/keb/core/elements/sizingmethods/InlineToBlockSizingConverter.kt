package nu.keb.core.elements.sizingmethods

import nu.keb.core.elements.Dimensions
import nu.keb.core.elements.FillDimensions
import nu.keb.core.elements.InlineSizingMethod
import nu.keb.core.elements.KNode
import nu.keb.core.elements.MinDimensions
import nu.keb.core.elements.WrapDimensions
import org.w3c.dom.CanvasRenderingContext2D

class InlineToBlockSizingConverter(val inlineSizing: InlineSizingMethod, ownerNode: KNode) : BlockSizingMethod {

    private val nodeSize = NodeSize()

    override fun calculateWidth(
        dimensions: Dimensions,
        twoDContext: CanvasRenderingContext2D,
    ): Double {
        val minWidth =
            inlineSizing.calculateFlowDimensions(
                twoDContext,
                0.0,
                0.0
            ).lastLineWidth
        val newWidth = when (dimensions) {
            is WrapDimensions -> {
                inlineSizing.calculateFlowDimensions(
                    twoDContext,
                    1000000.0,
                    1000000.0
                ).lastLineWidth
            }
            is MinDimensions -> {
                return minWidth
            }

            is FillDimensions -> {
                inlineSizing.calculateFlowDimensions(twoDContext, dimensions.size, dimensions.size)
                dimensions.size
            }
        }
        nodeSize.width = newWidth
        nodeSize.minWidth = minWidth
        nodeSize.innerWidth = newWidth
        return newWidth
    }

    override fun calculateHeight(
        dimensions: Dimensions,
        twoDContext: CanvasRenderingContext2D,
    ): Double {
        val newHeight = when (dimensions) {
            is WrapDimensions -> inlineSizing.getHeight()
            is FillDimensions -> dimensions.size
            is MinDimensions -> {
                inlineSizing.getHeight()
            }
        }
        nodeSize.height = newHeight
        nodeSize.minHeight = inlineSizing.getHeight()
        nodeSize.innerHeight = newHeight
        return newHeight
    }

    override fun getNodeSize(): NodeSize {
        return nodeSize
    }

    override fun recalculateSize() {
        inlineSizing.recalculateSize()
    }

    override fun mouseIsOver(x: Double, y: Double): Boolean {
        return inlineSizing.mouseIsOver(x, y)
    }

    override fun getOverriddenWidth(): Dimensions? {
        return null
    }

    override fun getOverriddenHeight(): Dimensions? {
        return null
    }

    override fun getCorner(corner: Corner): Pair<Double, Double> {
        return when (corner) {
            Corner.TOP_LEFT -> 0.0 to 0.0
            Corner.TOP_RIGHT -> nodeSize.width to 0.0
            Corner.BOTTOM_LEFT -> 0.0 to nodeSize.height
            Corner.BOTTOM_RIGHT -> nodeSize.width to nodeSize.height
        }
    }
}