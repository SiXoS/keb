package nu.keb.core.elements.computational

import nu.keb.core.RenderContext
import nu.keb.core.elements.EmptyNodeSizingMethod
import nu.keb.core.elements.KElement
import nu.keb.core.elements.KNode
import nu.keb.core.elements.KNodeWithChildren
import nu.keb.core.elements.RenderPhase
import nu.keb.core.elements.sizingmethods.SizingMethod
import nu.keb.core.state.NullableState
import nu.keb.core.state.ObjectState
import nu.keb.core.state.PrimitiveState
import nu.keb.core.utils.Cloneable

class KNullable<T: Cloneable<T>, O: ObjectState<T, O>, NS: NullableState<T, O, NS, P>, P : PrimitiveState<O?, NS>>(
    val nullableState: NullableState<T, O, NS, P>,
    val setCase: (objectState: O) -> KElement
): KElement {

    var nullCase: KElement? = null

    override fun createNode(parent: KNode): KNode {
        return KNullableNode(nullableState, setCase, nullCase, parent)
    }

    fun els(nullCase: KElement): KElement {
        this.nullCase = nullCase
        return this
    }
}

fun <M, T: Cloneable<T>, O: ObjectState<T, O>, NS: NullableState<T, O, NS, P>, P : PrimitiveState<O?, NS>> KNodeWithChildren<M>.kNullable(nullableState: NS, modifiers: M? = null, setCase: (objectState: O) -> KElement): KNullable<T, O, NS, P> {
    val kNullable = KNullable(nullableState, setCase)
    this.add(kNullable, modifiers)
    return kNullable
}

class KNullableNode<T: Cloneable<T>, O: ObjectState<T, O>, NS: NullableState<T, O, NS, P>, P : PrimitiveState<O?, NS>>(
    val nullableState: NullableState<T, O, NS, P>,
    val setCase: (objectState: O) -> KElement,
    val nullCase: KElement?,
    parent: KNode,
): KNode(parent, EmptyNodeSizingMethod()) {

    var activeElement: KNode? = null
    var wasNull: Boolean? = null

    init {
        updateActiveElement()
        nullableState.listen {
            dirty = true
        }
    }

    override fun handleHoverPoppers(
        x: Double,
        y: Double,
        hoveringNodes: MutableList<KNode>,
    ): Boolean {
        return activeElement?.handleHoverPoppers(x, y, hoveringNodes) ?: false
    }

    override fun beforeRecalculate() {
        if (updateActiveElement()) {
            parent?.markDirty()
        }
    }

    private fun updateActiveElement(): Boolean {
        val isNull = nullableState.value == null
        if (wasNull != isNull) {
            wasNull = isNull
            activeElement = if (isNull) {
                nullCase?.createNode(this)
            } else {
                setCase.invoke(nullableState.value!!).createNode(this)
            }
            activeElement?.let { sizingMethod = it.sizingMethod }
            return true
        }
        return false
    }

    override fun render(
        renderContext: RenderContext,
        x: Double,
        y: Double,
        renderPhase: RenderPhase,
    ) {
        activeElement?.render(renderContext, x, y, renderPhase)
    }

    override fun doHandleHoverChildren(x: Double, y: Double, hoveringNodes: MutableList<KNode>): Boolean {
        return activeElement?.handleHover(x, y, hoveringNodes) ?: false
    }

    override fun handleHoverChildrenPoppers(x: Double, y: Double, hoveringNodes: MutableList<KNode>): Boolean {
        return activeElement?.handleHoverPoppers(x, y, hoveringNodes) ?: false
    }
}