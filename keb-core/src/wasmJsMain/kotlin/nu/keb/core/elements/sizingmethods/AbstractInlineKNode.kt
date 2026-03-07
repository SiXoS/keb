package nu.keb.core.elements

import nu.keb.core.elements.sizingmethods.Corner
import nu.keb.core.elements.sizingmethods.SizingMethod
import org.w3c.dom.CanvasRenderingContext2D

interface InlineSizingMethod : SizingMethod {
    fun calculateFlowDimensions(
        twoDContext: CanvasRenderingContext2D,
        firstLineWidth: Double,
        fullWidth: Double,
    ): FlowNodeDimensions

    fun getHeight(): Double
}

abstract class AbstractInlineKNode(parent: KNode) : KNode(parent, EmptyNodeSizingMethod()), InlineSizingMethod {

    var lastDimensions = FlowNodeDimensions(
        0.0,
        0.0,
        0.0,
        0.0,
        0.0,
        false,
        0.0
    )
    var lastFullWidth = 0.0
    var lastFirstLineWidth = 0.0

    init {
        sizingMethod = this
    }

    override fun calculateFlowDimensions(
        twoDContext: CanvasRenderingContext2D,
        firstLineWidth: Double,
        fullWidth: Double,
    ): FlowNodeDimensions {
        if (firstLineWidth != lastFirstLineWidth || fullWidth != lastFullWidth) {
            lastDimensions = doCalculateFlowDimensions(twoDContext, firstLineWidth, fullWidth)
            lastFullWidth = fullWidth
            lastFirstLineWidth = firstLineWidth
        }
        return lastDimensions
    }

    override fun getCorner(corner: Corner): Pair<Double, Double> {
        return when (corner) {
            Corner.TOP_LEFT -> lastDimensions.firstLineOffset to 0.0
            Corner.TOP_RIGHT -> if (lastDimensions.continuationLineHeight !== null && !lastDimensions.breaksLine) {
                (lastDimensions.firstLineOffset + lastDimensions.lastLineWidth) to 0.0
            } else {
                lastFullWidth to 0.0
            }

            Corner.BOTTOM_LEFT -> lastDimensions.firstLineOffset to getHeight()
            Corner.BOTTOM_RIGHT -> if (lastDimensions.continuationLineHeight !== null && !lastDimensions.breaksLine) {
                (lastDimensions.firstLineOffset + lastDimensions.lastLineWidth) to getHeight()
            } else {
                lastFullWidth to getHeight()
            }
        }
    }

    override fun getHeight(): Double {
        val firstLineHeight = if (lastDimensions.continuationLineHeight != null && lastDimensions.breaksLine) {
            lastDimensions.continuationLineHeight!!
        } else {
            0.0
        }
        return firstLineHeight + lastDimensions.middlePartHeight + lastDimensions.lastLineHeight
    }

    protected abstract fun doCalculateFlowDimensions(
        twoDContext: CanvasRenderingContext2D,
        firstLineWidth: Double,
        fullWidth: Double,
    ): FlowNodeDimensions

    protected abstract fun doCalculateMinWidth(twoDContext: CanvasRenderingContext2D): Double

    override fun mouseIsOver(x: Double, y: Double): Boolean {
        val mouseX = kontext.getMouseX()?.toDouble()
        val mouseY = kontext.getMouseY()?.toDouble()
        if (mouseX == null || mouseY == null) {
            return false
        }
        val maxHeight = getHeight()
        if (mouseX > x && mouseY > y && mouseX < (x + lastFullWidth) && mouseY < (y + maxHeight)) {
            val mouseOffsetX = mouseX - x
            val mouseOffsetY = mouseY - y
            if (lastDimensions.continuationLineHeight != null && mouseOffsetY < lastDimensions.continuationLineHeight!!) {
                return mouseOffsetX > lastDimensions.firstLineOffset
            }
            val middlePartStartY = lastDimensions.continuationLineHeight ?: 0.0
            val middlePartEndY = lastDimensions.middlePartHeight + middlePartStartY
            if (mouseOffsetY > middlePartStartY && mouseOffsetY < middlePartEndY) {
                return true
            }
            if (mouseOffsetX < lastDimensions.lastLineWidth) {
                return true
            }
        }
        return false
    }

    override fun recalculateSize() {
        val newDimensions = doCalculateFlowDimensions(kontext.renderingContext, lastFirstLineWidth, lastFullWidth)
        if (newDimensions != lastDimensions) {
            lastDimensions = newDimensions
            parent?.markDirty()
        }
    }
}