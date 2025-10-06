package nu.keb.core.elements

import nu.keb.core.ContentWrap
import nu.keb.core.SizeBase
import nu.keb.core.SizeFill
import nu.keb.core.Sizing
import org.w3c.dom.CanvasRenderingContext2D
import kotlin.math.abs
import nu.keb.core.decorations.Background

data class StackNode<T: Sizing>(
    val kElement: KElement,
    val sizing: T,
    val justify: Justify,
)

sealed interface Dimensions

class WrapDimensions(): Dimensions

data class FillDimensions(val size: Double): Dimensions {

    override fun equals(other: Any?): Boolean {
        return other != null && other is FillDimensions && abs(size - other.size) < 0.01
    }

    override fun hashCode(): Int {
        return size.hashCode()
    }
}

data class Size(val size: Double)

fun <T> calculateSizeForFillChildren(
    spaceForFillElements: Double,
    nodes: Collection<T>,
    calculateSize: (KElement, Dimensions) -> Size,
    sizing: (T) -> SizeFill,
    kElement: (T) -> KElement
): Double {
    val oneWeightSize = spaceForFillElements / nodes.sumOf { sizing(it).weight }
    val usedByFill = nodes.sumOf {
        calculateSize(kElement(it), FillDimensions(oneWeightSize * sizing(it).weight.toDouble())).size
    }
    return usedByFill
}

fun <T> calculateSizeForBaseChildren(
    nodes: Collection<T>,
    remainingSpaceForPreferred: Double,
    calculateSize: (KElement, Dimensions) -> Size,
    sizing: (T) -> SizeBase,
    kElement: (T) -> KElement
): Double {
    val preferredBasedSize = nodes.sumOf { sizing(it).preferred }
    return if (remainingSpaceForPreferred < preferredBasedSize) {
        var sizeTaken = 0.0
        var sizeRemaining = remainingSpaceForPreferred
        var childrenLeft = nodes.size
        var sizeToTry = sizeRemaining / childrenLeft
        val ordered = nodes.sortedByDescending { sizing(it).minSize }
        for (node in ordered) {
            val size = sizing(node)
            val actualSize = if (size.minSize > sizeToTry) {
                calculateSize(kElement(node), FillDimensions(size.minSize.toDouble())).size
            } else {
                sizeToTry
            }
            sizeTaken += actualSize
            sizeRemaining -= actualSize
            if (--childrenLeft > 0) {
                sizeToTry = sizeRemaining / childrenLeft
            }
        }
        sizeTaken
    } else {
        nodes.sumOf { calculateSize(kElement(it), FillDimensions(sizing(it).preferred.toDouble())).size }
    }
}

enum class Justify {
    Center,
    Stretch,
    Start,
    End,
}

enum class Axis {X, Y}

open class KHorizontalStack(init: KHorizontalStack.() -> Unit): KStack(Axis.X) {

    init {
        init.invoke(this)
    }

    fun add(width: Sizing = SizeFill(), height: Justify = Justify.Stretch, child: KElement) {
        addChild(width, height, child)
    }

}
open class KVerticalStack(init: KVerticalStack.() -> Unit): KStack(Axis.Y) {

    init {
        init.invoke(this)
    }

    fun add(width: Justify = Justify.Stretch, height: Sizing = SizeFill(), child: KElement) {
        addChild(height, width, child)
    }

}

open class KStack(private val mainAxis: Axis = Axis.X): KElement() {

    protected val wrapChildren: MutableList<StackNode<ContentWrap>> = ArrayList()
    protected val baseChildren: MutableList<StackNode<SizeBase>> = ArrayList()
    protected val fillChildren: MutableList<StackNode<SizeFill>> = ArrayList()
    protected val allChildren: MutableList<StackNode<Sizing>> = ArrayList()

    protected fun addChild(mainAxis: Sizing, offAxis: Justify, kElement: KElement) {
        kElement.parent = this
        allChildren.add(StackNode(kElement, mainAxis, offAxis))
        when (mainAxis) {
            is ContentWrap -> wrapChildren.add(StackNode(kElement, mainAxis, offAxis))
            is SizeBase -> baseChildren.add(StackNode(kElement, mainAxis, offAxis))
            is SizeFill -> fillChildren.add(StackNode(kElement, mainAxis, offAxis))
        }
    }

    override fun doRender(twoDContext: CanvasRenderingContext2D, x: Double, y: Double): Size {
        var newX = x
        var newY = y
        for (node in allChildren) {
            node.kElement.render(twoDContext, newX, newY)
            if (mainAxis == Axis.X) {
                newX += node.kElement.width.size
            } else {
                newY += node.kElement.height.size
            }
        }
        return width
    }

    override fun doAfterCalculateSize() {
        allChildren.forEach { it.kElement.afterCalculateSize() }
    }

    override fun doCalculateWidth(dimensions: Dimensions, twoDContext: CanvasRenderingContext2D): Size {
        return if (mainAxis == Axis.X) {
            calculateSizeForMainAxis(dimensions) { kElement, dimensions ->
                kElement.calculateWidth(
                    dimensions,
                    twoDContext
                )
            }
        } else {
            calculateSizeForOffAxis(dimensions) { kElement, dimensions -> kElement.calculateWidth(dimensions, twoDContext) }
        }
    }

    private fun calculateSizeForMainAxis(dimensions: Dimensions, calculateSize: (KElement, Dimensions) -> Size): Size = when (dimensions) {
        is FillDimensions -> {
            val usedSizeByWrapped =
                wrapChildren.sumOf { calculateSize(it.kElement, WrapDimensions()).size }
            val minFillSize = fillChildren.sumOf { it.sizing.minSize }
            val remainingSpaceForPreferred = dimensions.size - (minFillSize + usedSizeByWrapped)
            val usedSpaceByPreferred = calculateSizeForBaseChildren(
                baseChildren,
                remainingSpaceForPreferred,
                calculateSize,
                { it.sizing },
                { it.kElement })
            val spaceForFillElements = dimensions.size - (usedSizeByWrapped + usedSpaceByPreferred)
            calculateSizeForFillChildren(
                spaceForFillElements,
                fillChildren,
                calculateSize,
                { it.sizing },
                { it.kElement },
            )
            Size(dimensions.size)
        }

        is WrapDimensions -> {
            Size(allChildren.sumOf { calculateSize(it.kElement, WrapDimensions()).size })
        }
    }

    override fun doCalculateHeight(
        dimensions: Dimensions,
        twoDContext: CanvasRenderingContext2D,
    ): Size {
        return if (mainAxis == Axis.X) {
            calculateSizeForOffAxis(dimensions) { kElement, childDimensions -> kElement.calculateHeight(childDimensions, twoDContext) }
        } else {
            calculateSizeForMainAxis(dimensions) { kElement, childDimensions -> kElement.calculateHeight(childDimensions, twoDContext) }
        }
    }

    private fun calculateSizeForOffAxis(
        dimensions: Dimensions,
        calculateSize: (KElement, Dimensions) -> Size,
    ): Size {
        return when (dimensions) {
            is FillDimensions -> {
                allChildren.forEach { child ->
                    if (child.justify == Justify.Stretch) {
                        calculateSize(child.kElement, dimensions)
                    } else {
                        calculateSize(child.kElement, WrapDimensions())
                    }
                }
                Size(dimensions.size)
            }

            is WrapDimensions -> {
                val size = allChildren.maxOfOrNull {
                    calculateSize(it.kElement, WrapDimensions()).size
                }
                if(border?.color == "#CCC"){
                    println("size $size")
                }
                if (size != null) {
                    allChildren.filter { it.justify == Justify.Stretch }
                        .forEach { child -> calculateSize(child.kElement, FillDimensions(size)) }
                }
                Size(size ?: 0.0)
            }
        }
    }

}