package nu.keb.core.elements.computational

import nu.keb.core.RenderContext
import nu.keb.core.elements.FunctionKElement
import nu.keb.core.elements.KElement
import nu.keb.core.elements.EmptyNodeSizingMethod
import nu.keb.core.elements.KNode
import nu.keb.core.elements.KNodeWithChildren
import nu.keb.core.elements.RenderPhase
import nu.keb.core.elements.sizingmethods.SizingMethod
import nu.keb.core.state.ReadableState

class KIf(val condition: ReadableState<Boolean>, val trueCase: KElement): KElement {
    var falseCase: KElement? = null

    override fun createNode(parent: KNode): KNode {
        return KIfNode(condition, trueCase, falseCase, parent)
    }

    fun elseIf(condition: ReadableState<Boolean>, trueCase: KElement): KIf {
        val elseIfCase = KIf(condition, trueCase)
        falseCase = elseIfCase
        return elseIfCase
    }

    fun els(falseCase: KElement): KElement {
        this.falseCase = falseCase
        return this
    }

}

fun <T> KNodeWithChildren<T>.kIf(condition: ReadableState<Boolean>, modifiers: T? = null, trueCase: KElement): KIf {
    val kif = KIf(condition, trueCase)
    this.add(FunctionKElement {
        kif.createNode(it)
    }, modifiers)
    return kif
}

class KIfNode(val condition: ReadableState<Boolean>, val trueCase: KElement, val falseCase: KElement?, parent: KNode): KNode(parent,
    EmptyNodeSizingMethod()
) {

    var activeNode: KNode? = null
    var prevConditionValue: Boolean? = null

    init {
        updateActiveElement()
        condition.listen {
            dirty = true
        }
    }

    private fun updateActiveElement(): Boolean {
        if (prevConditionValue != condition.getValue()) {
            prevConditionValue = condition.getValue()
            activeNode = if (condition.getValue()) {
                trueCase.createNode(this)
            } else {
                falseCase?.createNode(this)
            }
            activeNode?.let { this.sizingMethod = it.sizingMethod }
            return true
        }
        return false
    }

    override fun beforeRecalculate() {
        if (updateActiveElement()) {
            parent?.markDirty()
        }
    }

    override fun handleHoverPoppers(
        x: Double,
        y: Double,
        hoveringNodes: MutableList<KNode>,
    ): Boolean {
        return activeNode?.handleHoverPoppers(x, y, hoveringNodes) ?: false
    }

    override fun render(
        renderContext: RenderContext,
        x: Double,
        y: Double,
        renderPhase: RenderPhase,
    ) {
        activeNode?.render(renderContext, x, y, renderPhase)
    }

    override fun doHandleHoverChildren(
        x: Double,
        y: Double,
        hoveringNodes: MutableList<KNode>,
    ): Boolean {
        return activeNode?.handleHover(x, y, hoveringNodes) ?: false
    }

    override fun handleHoverChildrenPoppers(x: Double, y: Double, hoveringNodes: MutableList<KNode>): Boolean {
        return activeNode?.handleHoverPoppers(x, y, hoveringNodes) ?: false
    }
}