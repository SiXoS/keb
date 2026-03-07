package nu.keb.core.elements

import nu.keb.core.RenderContext
import nu.keb.core.elements.sizingmethods.BlockSizingMethod
import nu.keb.core.utils.SingletonList
import nu.keb.core.utils.asFlattened
import org.w3c.dom.CanvasRenderingContext2D
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class StackNode(
    val kElement: KNode,
    val weight: Double,
    val align: Align?,
)

sealed interface Dimensions

class WrapDimensions(val squeezeSize: Double?) : Dimensions

class MinDimensions() : Dimensions

data class FillDimensions(val size: Double) : Dimensions {

    override fun equals(other: Any?): Boolean {
        return other != null && other is FillDimensions && abs(size - other.size) < 0.01
    }

    override fun hashCode(): Int {
        return size.hashCode()
    }

    override fun toString(): String {
        return "FillDimensions(size=$size)"
    }

}

fun calculateSizeForFillChildren(
    spaceForFillElements: Double,
    nodes: Collection<Pair<KNode, StackModifiers?>>,
    calculateSize: (BlockSizingMethod, Dimensions) -> Double,
): Double {
    var allNodeWeights = nodes.sumOf { it.second?.weight ?: 1.0 }
    var oneWeightSize = spaceForFillElements / allNodeWeights
    return nodes.sumOf { calculateSize(it.first.sizing(BlockSizingMethod::class), FillDimensions(oneWeightSize * (it.second?.weight ?: 1.0))) }
}

enum class Align {
    Center,
    Start,
    End,
    Stretch,
}

enum class Axis { X, Y }

fun <T> KNodeWithChildren<T>.kRow(
    modifiers: T? = null,
    spacing: Space? = null,
    init: KStack.() -> Unit
) {
    this.add(FunctionKElement { KStack(it, spacing, Axis.X).apply { init.invoke(this) } }, modifiers)
}

fun <T> KNodeWithChildren<T>.kStack(
    modifiers: T? = null,
    spacing: Space? = null,
    init: KStack.() -> Unit
) {
    this.add(FunctionKElement { KStack(it, spacing, Axis.Y).apply { init.invoke(this) } }, modifiers)
}

data class StackModifiers(
    val weight: Double = 1.0,
    val align: Align? = null,
)

enum class Space {
    Start,
    End,
    Around,
    Between,
    Centre,
    Evenly
}

open class KStack(
    parent: KNode,
    private val spacing: Space?,
    private val mainAxis: Axis = Axis.X,
) : AbstractSquareKNode(parent), KNodeWithChildren<StackModifiers> {

    protected val allChildren: MutableList<List<Pair<KNode, StackModifiers?>>> = ArrayList()
    private var sizeRemaining = 0.0

    override fun add(child: KElement, modifiers: StackModifiers?) {
        val childNode = child.createNode(this)
        allChildren.add(SingletonList(
            childNode to modifiers
        ))
    }

    override fun addCollection(producer: (parent: KNode) -> List<Pair<KNode, StackModifiers?>>) {
        allChildren.add(producer.invoke(this))
    }

    override fun doRender(renderContext: RenderContext, x: Double, y: Double, renderPhase: RenderPhase) {
        var newX = x
        var newY = y
        if (mainAxis == Axis.X) {
            newX += getInitialOffset()
        } else {
            newY += getInitialOffset()
        }
        val gap = getSpacingGap()
        for (node in allChildren.asFlattened()) {
            if (mainAxis == Axis.X) {
                node.first.render(renderContext, newX, getOffAxisJustifyOffset(node.first, node.second) + newY, renderPhase)
                newX += node.first.sizing(BlockSizingMethod::class).getNodeSize().width + gap
            } else {
                node.first.render(renderContext, getOffAxisJustifyOffset(node.first, node.second) + newX, newY, renderPhase)
                newY += node.first.sizing(BlockSizingMethod::class).getNodeSize().height + gap
            }
        }
    }

    fun getInitialOffset(): Double {
        return when (spacing) {
            Space.Start -> 0.0
            Space.End -> sizeRemaining
            Space.Around -> if (allChildren.isEmpty()) { 0.0 } else { sizeRemaining / (allChildren.size * 2) }
            Space.Between -> 0.0
            Space.Centre -> sizeRemaining / 2
            Space.Evenly -> sizeRemaining / (allChildren.size + 1)
            null -> 0.0
        }
    }

    fun getSpacingGap(): Double {
        return when (spacing) {
            Space.Start -> 0.0
            Space.End -> 0.0
            Space.Around -> sizeRemaining / (allChildren.size)
            Space.Between -> if (allChildren.size <= 1) { 0.0 } else { sizeRemaining / (allChildren.size - 1) }
            Space.Centre -> 0.0
            Space.Evenly -> sizeRemaining / (allChildren.size + 1)
            null -> 0.0
        }
    }

    fun getOffAxisJustifyOffset(node: KNode, modifiers: StackModifiers?): Double {
        if (modifiers == null || modifiers.align == null || modifiers.align == Align.Start || modifiers.align == Align.Stretch) {
            return 0.0
        }
        val elementSize = if (mainAxis == Axis.X) {
            node.sizing(BlockSizingMethod::class).getNodeSize().height
        } else {
            node.sizing(BlockSizingMethod::class).getNodeSize().width
        }
        val thisSize = if (mainAxis == Axis.X) {
            nodeSize().innerHeight
        } else {
            nodeSize().innerWidth
        }
        if (modifiers.align == Align.Center) {
            return (thisSize - elementSize) / 2.0
        } else if (modifiers.align == Align.End) {
            return thisSize - elementSize
        }
        throw UnsupportedOperationException("Unknown Align: ${modifiers.align}")
    }

    override fun handleHoverChildren(x: Double, y: Double, hoveringNodes: MutableList<KNode>): Boolean {
        var newX = x
        var newY = y
        if (mainAxis == Axis.X) {
            newX += getInitialOffset()
        } else {
            newY += getInitialOffset()
        }
        val gap = getSpacingGap()
        for (node in allChildren.asFlattened()) {
            if (mainAxis == Axis.X) {
                if (node.first.handleHover(newX, newY + getOffAxisJustifyOffset(node.first, node.second), hoveringNodes)) {
                    return true
                }
                newX += node.first.sizing(BlockSizingMethod::class).getNodeSize().width + gap
            } else {
                if (node.first.handleHover(newX + getOffAxisJustifyOffset(node.first, node.second), newY, hoveringNodes)) {
                    return true
                }
                newY += node.first.sizing(BlockSizingMethod::class).getNodeSize().height + gap
            }
        }
        return false
    }

    override fun handleHoverChildrenPoppers(x: Double, y: Double, hoveringNodes: MutableList<KNode>): Boolean {
        var newX = x
        var newY = y
        if (mainAxis == Axis.X) {
            newX += getInitialOffset()
        } else {
            newY += getInitialOffset()
        }
        val gap = getSpacingGap()
        for (node in allChildren.asFlattened()) {
            if (mainAxis == Axis.X) {
                if (node.first.handleHoverPoppers(newX, newY + getOffAxisJustifyOffset(node.first, node.second), hoveringNodes)) {
                    return true
                }
                newX += node.first.sizing(BlockSizingMethod::class).getNodeSize().width + gap
            } else {
                if (node.first.handleHoverPoppers(newX + getOffAxisJustifyOffset(node.first, node.second), newY, hoveringNodes)) {
                    return true
                }
                newY += node.first.sizing(BlockSizingMethod::class).getNodeSize().height + gap
            }
        }
        return false
    }

    override fun doCalculateWidth(dimensions: Dimensions, twoDContext: CanvasRenderingContext2D): Double {
        return if (mainAxis == Axis.X) {
            calculateSizeForMainAxis(dimensions, { sizing, dimensions ->
                sizing.calculateWidth(
                    dimensions,
                    twoDContext
                )
            }, { it.getOverriddenWidth() != null })
        } else {
            calculateSizeForOffAxis(dimensions) { kElement, dimensions ->
                kElement.calculateWidth(
                    dimensions,
                    twoDContext
                )
            }
        }
    }

    private fun calculateSizeForMainAxis(dimensions: Dimensions, calculateSize: (BlockSizingMethod, Dimensions) -> Double, isWrapped: (BlockSizingMethod) -> Boolean): Double {
        val actualDimensions = when (dimensions) {
            is MinDimensions -> dimensions
            is WrapDimensions -> dimensions
            is FillDimensions -> if (spacing != null) WrapDimensions(null) else dimensions
        }
        val childrenWidth = when (actualDimensions) {
            is FillDimensions -> {
                val splitChildren = allChildren.asFlattened().groupBy { isWrapped(it.first.sizing(BlockSizingMethod::class)) }
                val usedSizeByWrapped =
                    splitChildren[true]?.sumOf { calculateSize(it.first.sizing(BlockSizingMethod::class), WrapDimensions(null)) } ?: 0.0
                val spaceForFillElements = max(0.0, actualDimensions.size - usedSizeByWrapped)
                val sizeUsedByFillChildren = calculateSizeForFillChildren(
                    spaceForFillElements,
                    splitChildren[false] ?: emptyList(),
                    calculateSize,
                )
                val fullSize = sizeUsedByFillChildren + usedSizeByWrapped
                sizeRemaining = max(actualDimensions.size - fullSize, 0.0)
                fullSize
            }

            is MinDimensions -> {
                allChildren.asFlattened().sumOf { calculateSize(it.first.sizing(BlockSizingMethod::class), dimensions) }
            }

            is WrapDimensions -> {
                val optimisticResult = allChildren.asFlattened().sumOf { calculateSize(it.first.sizing(BlockSizingMethod::class), dimensions) }
                if (actualDimensions.squeezeSize != null && optimisticResult > actualDimensions.squeezeSize) {
                    allChildren.asFlattened().sumOf { calculateSize(it.first.sizing(BlockSizingMethod::class),
                        WrapDimensions(0.0)) }
                } else {
                    optimisticResult
                }
            }
        }
        return when (dimensions) {
            is FillDimensions -> {
                sizeRemaining = dimensions.size - childrenWidth
                dimensions.size
            }
            is WrapDimensions -> childrenWidth
            is MinDimensions -> childrenWidth
        }
    }

    override fun doCalculateHeight(
        dimensions: Dimensions,
        twoDContext: CanvasRenderingContext2D,
    ): Double {
        return if (mainAxis == Axis.X) {
            calculateSizeForOffAxis(dimensions) { kElement, childDimensions ->
                kElement.calculateHeight(
                    childDimensions,
                    twoDContext
                )
            }
        } else {
            calculateSizeForMainAxis(dimensions, { kElement, childDimensions ->
                kElement.calculateHeight(
                    childDimensions,
                    twoDContext
                )
            }, { it.getOverriddenHeight() != null })
        }
    }

    private fun calculateSizeForOffAxis(
        dimensions: Dimensions,
        calculateSize: (BlockSizingMethod, Dimensions) -> Double,
    ): Double {
        return when (dimensions) {
            is FillDimensions -> {
                val greatestMinSize = allChildren.asFlattened().maxOf { calculateSize(it.first.sizing(BlockSizingMethod::class), MinDimensions()) }
                val squeezeSize = max(greatestMinSize, dimensions.size)
                allChildren.asFlattened().maxOf { child ->
                    if (child.second?.align == null) {
                        calculateSize(child.first.sizing(BlockSizingMethod::class), FillDimensions(squeezeSize))
                    } else {
                        calculateSize(child.first.sizing(BlockSizingMethod::class), WrapDimensions(squeezeSize))
                    }
                }
            }

            is MinDimensions -> {
                allChildren.asFlattened().maxOf { calculateSize(it.first.sizing(BlockSizingMethod::class), MinDimensions()) }
            }

            is WrapDimensions -> {
                val size = allChildren.asFlattened().maxOfOrNull {
                    calculateSize(it.first.sizing(BlockSizingMethod::class), WrapDimensions(dimensions.squeezeSize))
                }
                if (size != null) {
                    allChildren.asFlattened().filter { it.second?.align == Align.Stretch || it.second?.align == null }.forEach {
                        calculateSize(it.first.sizing(BlockSizingMethod::class), FillDimensions(size))
                    }
                }
                size ?: 0.0
            }
        }
    }

}