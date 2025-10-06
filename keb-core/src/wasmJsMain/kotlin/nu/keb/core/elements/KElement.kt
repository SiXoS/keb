package nu.keb.core.elements

import nu.keb.core.decorations.Background
import nu.keb.core.decorations.Border
import nu.keb.core.dirtyKElements
import nu.keb.core.renderingContext
import org.w3c.dom.CanvasRenderingContext2D

data class Padding(val top: Double, val right: Double, val bottom: Double, val left: Double)

abstract class KElement() {
    protected var dirty = true
        set(value) {
            if (value) {
                dirtyKElements.add(this)
            }
            field = value
        }
    protected var otherDimensionChanged: Boolean = false
    internal var width = Size(0.0)
    protected var lastWidthDimensions: Dimensions? = null
    internal var height = Size(0.0)
    protected var lastHeightDimensions: Dimensions? = null
    internal var parent: KElement? = null
    internal var hasRecalculated = false

    internal var background: Background? = null
    internal var border: Border? = null
    internal var padding: Padding? = null

    fun decorate(background: Background) {
        this.background = background
    }
    fun decorate(border: Border) {
        this.border = border
    }
    fun pad(padding: Double) {
        this.padding = Padding(padding, padding, padding, padding)
    }
    fun pad(verticalPadding: Double, horizontalPadding: Double) {
        this.padding = Padding(verticalPadding,horizontalPadding , verticalPadding,horizontalPadding )
    }
    fun pad(top: Double = 0.0, right: Double = 0.0, bottom: Double = 0.0, left: Double = 0.0) {
        this.padding = Padding(top, right, bottom, left)
    }

    fun calculateWidth(dimensions: Dimensions, twoDContext: CanvasRenderingContext2D): Size {
        if (dirty || otherDimensionChanged || dimensions != lastWidthDimensions) {
            width = recalculateWidth(dimensions, twoDContext)
            lastWidthDimensions = dimensions
            otherDimensionChanged = true
        }
        return width
    }

    private fun recalculateWidth(dimensions: Dimensions, twoDContext: CanvasRenderingContext2D): Size {
        val widthPadding = (padding?.left ?: 0.0) + (padding?.right ?: 0.0)
        val baseWidth = when (dimensions) {
            is WrapDimensions -> {
                doCalculateWidth(dimensions, twoDContext).size
            }
            is FillDimensions -> {
                doCalculateWidth(FillDimensions(dimensions.size - widthPadding), twoDContext).size
            }
        }
        return Size(baseWidth + widthPadding)
    }

    fun calculateHeight(dimensions: Dimensions, twoDContext: CanvasRenderingContext2D): Size {
        if (dirty || otherDimensionChanged || dimensions != lastHeightDimensions) {
            height = recalculateHeight(dimensions, twoDContext)
            lastHeightDimensions = dimensions
            otherDimensionChanged = true
        }
        return height
    }

    private fun recalculateHeight(dimensions: Dimensions, twoDContext: CanvasRenderingContext2D): Size {
        val heightPadding = (padding?.top ?: 0.0) + (padding?.bottom ?: 0.0)
        val baseHeight = when (dimensions) {
            is WrapDimensions -> {
                doCalculateHeight(dimensions, twoDContext).size
            }
            is FillDimensions -> {
                doCalculateHeight(FillDimensions(dimensions.size - heightPadding), twoDContext).size
            }
        }
        return Size(baseHeight + heightPadding)
    }

    fun afterCalculateSize() {
        dirty = false
        otherDimensionChanged = false
    }

    fun recalculateSize() {
        if (hasRecalculated) {
            return
        }
        hasRecalculated = true
        var didGetNewSize = false
        lastWidthDimensions?.also {
            val newWidth = recalculateWidth(it, renderingContext!!)
            if (newWidth != width) {
                width = newWidth
                didGetNewSize = true
            }
        }
        lastHeightDimensions?.also {
            val newHeight = recalculateHeight(it, renderingContext!!)
            if (newHeight != height) {
                height = newHeight
                didGetNewSize = true
            }
        }
        if (didGetNewSize) {
            parent?.recalculateSize()
        }
    }

    fun render(twoDContext: CanvasRenderingContext2D, x: Double, y: Double): Size {
        hasRecalculated = false
        background?.render(x, y, width.size, height.size, twoDContext)
        if (background != null && padding != null) {
            println("Drawing x: $x y:$y width:$width height:$height, padding: $padding ")
        }
        val temp = doRender(twoDContext, x + (padding?.left ?: 0.0), y + (padding?.top ?: 0.0))
        border?.render(x, y, width.size, height.size, twoDContext)
        return temp
    }

    protected abstract fun doCalculateWidth(dimensions: Dimensions, twoDContext: CanvasRenderingContext2D): Size
    protected abstract fun doCalculateHeight(dimensions: Dimensions, twoDContext: CanvasRenderingContext2D): Size
    protected abstract fun doRender(twoDContext: CanvasRenderingContext2D, x: Double, y: Double): Size
    protected abstract fun doAfterCalculateSize()
}