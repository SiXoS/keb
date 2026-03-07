package nu.keb.core.elements

import nu.keb.core.elements.sizingmethods.BlockSizingMethod
import nu.keb.core.elements.sizingmethods.Corner
import org.w3c.dom.CanvasRenderingContext2D

class BlockToInlineSizingMethod(val block: BlockSizingMethod) : InlineSizingMethod {

    override fun calculateFlowDimensions(
        twoDContext: CanvasRenderingContext2D,
        firstLineWidth: Double,
        fullWidth: Double,
    ): FlowNodeDimensions {
        block.calculateWidth(WrapDimensions(null), twoDContext)
        block.calculateHeight(WrapDimensions(null), twoDContext)
        return if (block.getNodeSize().width < firstLineWidth) {
            FlowNodeDimensions(
                block.getNodeSize().height,
                firstLineWidth - block.getNodeSize().width,
                0.0,
                block.getNodeSize().height,
                block.getNodeSize().width,
                false,
                fullWidth - firstLineWidth
            )
        } else {
            FlowNodeDimensions(
                null,
                fullWidth - block.getNodeSize().width,
                0.0,
                block.getNodeSize().height,
                block.getNodeSize().width,
                false,
                0.0
            )
        }
    }

    override fun getHeight(): Double {
        return block.getNodeSize().height
    }

    override fun recalculateSize() {
        block.recalculateSize()
    }

    override fun mouseIsOver(x: Double, y: Double): Boolean {
        return block.mouseIsOver(x, y)
    }

    override fun getCorner(corner: Corner): Pair<Double, Double> {
        return block.getCorner(corner)
    }
}