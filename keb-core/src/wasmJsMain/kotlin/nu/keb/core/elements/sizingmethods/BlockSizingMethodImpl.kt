package nu.keb.core.elements.sizingmethods

import nu.keb.core.elements.Dimensions
import nu.keb.core.elements.FillDimensions
import nu.keb.core.elements.KNode
import nu.keb.core.elements.MinDimensions
import nu.keb.core.elements.WrapDimensions
import org.w3c.dom.CanvasRenderingContext2D
import kotlin.math.min

interface BlockSizingMethod: SizingMethod {
    fun getOverriddenWidth(): Dimensions?
    fun getOverriddenHeight(): Dimensions?

    fun calculateWidth(dimensions: Dimensions, twoDContext: CanvasRenderingContext2D): Double
    fun calculateHeight(dimensions: Dimensions, twoDContext: CanvasRenderingContext2D): Double

    fun getNodeSize(): NodeSize
}

interface BlockSizingSubject {
    fun doCalculateWidth(dimensions: Dimensions, twoDContext: CanvasRenderingContext2D): Double
    fun doCalculateHeight(dimensions: Dimensions, twoDContext: CanvasRenderingContext2D): Double

    fun setScrollableActive(active: Boolean)
}

class BlockSizingMethodImpl<T>(val owner: T): BlockSizingMethod where T: BlockSizingSubject, T: KNode {

    val nodeSize = NodeSize()

    var lastHeightDimensions: Dimensions? = null
        private set
    var lastWidthDimensions: Dimensions? = null
        private set
    var widthChanged: Boolean = false
        private set

    var overriddenWidth: Dimensions? = null
    var overriddenHeight: Dimensions? = null
    var scrollable = false
        set(value) {
            if (field != value) {
                field = value
                owner.markDirty()
            }
        }

    override fun getCorner(corner: Corner): Pair<Double, Double> {
        return when (corner) {
            Corner.TOP_LEFT -> 0.0 to 0.0
            Corner.TOP_RIGHT -> nodeSize.width to 0.0
            Corner.BOTTOM_LEFT -> 0.0 to nodeSize.height
            Corner.BOTTOM_RIGHT -> nodeSize.width to nodeSize.height
        }
    }

    override fun getNodeSize(): NodeSize {
        return nodeSize
    }

    override fun calculateWidth(dimensions: Dimensions, twoDContext: CanvasRenderingContext2D): Double {
        if (nodeSize.minWidth == null) {
            nodeSize.minWidth = recalculateWidth(MinDimensions(), twoDContext)
        }
        if (dimensions is MinDimensions) {
            return nodeSize.minWidth!!
        }
        if (dimensions != lastWidthDimensions) {
            nodeSize.width = recalculateWidth(overrideDimension(dimensions, overriddenWidth), twoDContext)
            lastWidthDimensions = dimensions
            widthChanged = true
        }
        return nodeSize.width
    }

    private fun overrideDimension(base: Dimensions, overridden: Dimensions?): Dimensions {
        return when (overridden) {
            null -> base
            is MinDimensions -> base // Can't override with min dimension
            is WrapDimensions -> overridden
            is FillDimensions -> when (base) {
                is MinDimensions -> base
                is WrapDimensions -> if (base.squeezeSize != null && base.squeezeSize < overridden.size) {
                    FillDimensions(base.squeezeSize)
                } else overridden
                is FillDimensions -> FillDimensions(min(base.size, overridden.size))
            }
        }
    }

    private fun recalculateWidth(dimensions: Dimensions, twoDContext: CanvasRenderingContext2D): Double {
        val widthPadding = owner.parameters.padding.left.value + owner.parameters.padding.right.value
        val baseWidth = when (dimensions) {
            is WrapDimensions -> {
                val newSqueeze = dimensions.squeezeSize?.let { it - widthPadding }
                owner.doCalculateWidth(WrapDimensions(newSqueeze), twoDContext)
            }

            is MinDimensions -> {
                owner.doCalculateWidth(dimensions, twoDContext)
            }

            is FillDimensions -> {
                val sizeToUse = if (dimensions.size < nodeSize.minWidth!!) {
                    nodeSize.minWidth!!
                } else {
                    dimensions.size
                }
                owner.doCalculateWidth(FillDimensions(sizeToUse - widthPadding), twoDContext)
            }
        }
        nodeSize.innerWidth = baseWidth
        return baseWidth + widthPadding
    }

    override fun calculateHeight(dimensions: Dimensions, twoDContext: CanvasRenderingContext2D): Double {
        if (nodeSize.minHeight == null) {
            recalculateHeight(MinDimensions(), twoDContext)
        }
        if (dimensions is MinDimensions) {
            return if (scrollable) 0.0 else nodeSize.minHeight!!
        }
        if (widthChanged || dimensions != lastHeightDimensions) {
            recalculateHeight(overrideDimension(dimensions, overriddenHeight), twoDContext)
            lastHeightDimensions = dimensions
            widthChanged = false
        }
        return nodeSize.height
    }

    private fun recalculateHeight(dimensions: Dimensions, twoDContext: CanvasRenderingContext2D) {
        val heightPadding = owner.parameters.padding.top.value + owner.parameters.padding.bottom.value
        if (nodeSize.minHeight == null) {
            nodeSize.minHeight = calculateBaseHeight(MinDimensions(), heightPadding, twoDContext)
        }
        if (dimensions is MinDimensions) {
            return
        }
        val baseHeight = calculateBaseHeight(dimensions, heightPadding, twoDContext)
        val outerHeight = baseHeight + heightPadding
        if (scrollable) {
            println("ello")
        }
        val maxHeight = if (dimensions is WrapDimensions) {
            dimensions.squeezeSize
        } else if (dimensions is FillDimensions) {
            dimensions.size
        } else {
            null
        }
        if (scrollable && maxHeight != null && outerHeight > maxHeight) {
            owner.setScrollableActive(true)
            nodeSize.innerScrollHeight = baseHeight
            nodeSize.innerHeight = maxHeight - heightPadding
            nodeSize.height = maxHeight
        } else {
            owner.setScrollableActive(false)
            nodeSize.innerScrollHeight = null
            nodeSize.innerHeight = baseHeight
            nodeSize.height = baseHeight + heightPadding
        }
    }

    private fun calculateBaseHeight(
        dimensions: Dimensions,
        heightPadding: Double,
        twoDContext: CanvasRenderingContext2D,
    ): Double = when (dimensions) {
        is WrapDimensions -> {
            val newSqueeze = dimensions.squeezeSize?.let { it - heightPadding }
            owner.doCalculateHeight(WrapDimensions(newSqueeze), twoDContext)
        }

        is MinDimensions -> {
            owner.doCalculateHeight(dimensions, twoDContext)
        }

        is FillDimensions -> {
            owner.doCalculateHeight(FillDimensions(dimensions.size - heightPadding), twoDContext)
        }
    }

    override fun recalculateSize() {
        var didGetNewSize = false
        this.lastWidthDimensions?.let { overrideDimension(it, overriddenWidth) }?.also {
            val newMinWidth = recalculateWidth(MinDimensions(), owner.kontext.renderingContext)
            val newWidth = recalculateWidth(it, owner.kontext.renderingContext)
            lastWidthDimensions = it
            if (newWidth != nodeSize.width || newMinWidth != nodeSize.minWidth) {
                nodeSize.minWidth = newMinWidth
                nodeSize.width = newWidth
                didGetNewSize = true
            }
        }
        this.lastHeightDimensions?.let { overrideDimension(it, overriddenHeight) }?.also {
            val oldHeight = nodeSize.height
            val oldMinHeight = nodeSize.minHeight
            recalculateHeight(MinDimensions(), owner.kontext.renderingContext)
            recalculateHeight(it, owner.kontext.renderingContext)
            lastHeightDimensions = it
            if (oldHeight != nodeSize.height || oldMinHeight != nodeSize.minHeight) {
                didGetNewSize = true
            }
        }
        if (didGetNewSize) {
            owner.parent?.markDirty()
        }
    }

    override fun getOverriddenHeight(): Dimensions? {
        return overriddenHeight
    }

    override fun getOverriddenWidth(): Dimensions? {
        return overriddenWidth
    }

    override fun mouseIsOver(x: Double, y: Double): Boolean {
        if (owner.kontext.getMouseX() == null || owner.kontext.getMouseY() == null) {
            return false
        }
        return owner.kontext.getMouseX()!! >= x && owner.kontext.getMouseX()!! <= x + nodeSize.width && owner.kontext.getMouseY()!! >= y && owner.kontext.getMouseY()!! <= y + nodeSize.height
    }

}