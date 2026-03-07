package nu.keb.core.elements

import nu.keb.core.RenderContext
import nu.keb.core.elements.sizingmethods.BlockSizingMethod
import nu.keb.core.utils.SingletonList
import nu.keb.core.utils.asFlattened
import org.w3c.dom.CanvasRenderingContext2D

fun <T> KNodeWithChildren<T>.kOverlayed(modifiers: T? = null, init: (KOverlayed.() -> Unit)? = null) {
    add(FunctionKElement { KOverlayed(it).apply { init?.invoke(this) } }, modifiers)
}

class KOverlayed(parent: KNode): AbstractSquareKNode(parent), KNodeWithChildren<Unit> {

    val children = mutableListOf<List<Pair<KNode, Unit?>>>()

    override fun add(child: KElement, modifiers: Unit?) {
        children.add(SingletonList(child.createNode(this) to null))
    }

    override fun addCollection(producer: (parent: KNode) -> List<Pair<KNode, Unit?>>) {
        children.add(producer.invoke(this))
    }

    override fun doCalculateWidth(
        dimensions: Dimensions,
        twoDContext: CanvasRenderingContext2D,
    ): Double {
        return children.asFlattened().maxOf { child -> child.first.sizing(BlockSizingMethod::class).calculateWidth(dimensions, twoDContext) }
    }

    override fun doCalculateHeight(
        dimensions: Dimensions,
        twoDContext: CanvasRenderingContext2D,
    ): Double {
        val sizes = children.asFlattened().map { it.first.sizing(BlockSizingMethod::class).calculateHeight(dimensions, twoDContext) }
        return sizes.maxOf { it }
    }

    override fun doRender(renderContext: RenderContext, x: Double, y: Double, renderPhase: RenderPhase) {
        children.asFlattened().forEach { it.first.render(renderContext, x, y, renderPhase) }
    }

    override fun handleHoverChildren(x: Double, y: Double, hoveringNodes: MutableList<KNode>): Boolean {
        return children.asFlattened().reversed().any { it.first.handleHover(x, y, hoveringNodes) }
    }

    override fun handleHoverChildrenPoppers(x: Double, y: Double, hoveringNodes: MutableList<KNode>): Boolean {
        return children.asFlattened().reversed().any { it.first.handleHoverPoppers(x, y, hoveringNodes) }
    }
}