package nu.keb.core.elements.computational

import nu.keb.core.state.Add
import nu.keb.core.state.Clear
import nu.keb.core.state.Remove
import nu.keb.core.state.PrimitiveState
import nu.keb.core.state.SL
import nu.keb.core.state.Update
import nu.keb.core.ContentWrap
import nu.keb.core.SizeBase
import nu.keb.core.SizeFill
import nu.keb.core.Sizing
import nu.keb.core.elements.Axis
import nu.keb.core.elements.Justify
import nu.keb.core.elements.KElement
import nu.keb.core.elements.KStack
import nu.keb.core.elements.StackNode
import nu.keb.core.state.ReadableState

class KList<T, RS: ReadableState<T>>(children: SL<T, RS>, val sizing: Sizing, val mapper: (RS) -> KElement) : KStack(Axis.X) {

    init {
        children.forEach {
            val child = mapper(it)
            child.parent = this
            allChildren.add(StackNode(child, sizing, Justify.Start))
            when (sizing) {
                is SizeFill -> fillChildren.add(StackNode(child, sizing, Justify.Start))
                is SizeBase -> baseChildren.add(StackNode(child, sizing, Justify.Start))
                is ContentWrap -> wrapChildren.add(StackNode(child, sizing, Justify.Start))
            }
        }
        children.listen { modification ->
            when (modification) {
                is Add<*, *> -> {
                    val child = mapper(modification.value as RS)
                    child.parent = this
                    allChildren.add(StackNode(child, sizing, Justify.Start))
                    when (sizing) {
                        is SizeFill -> fillChildren.add(StackNode(child, sizing, Justify.Start))
                        is SizeBase -> baseChildren.add(StackNode(child, sizing, Justify.Start))
                        is ContentWrap -> wrapChildren.add(StackNode(child, sizing, Justify.Start))
                    }
                }

                is Clear<T> -> {
                    allChildren.clear()
                    fillChildren.clear()
                    wrapChildren.clear()
                    baseChildren.clear()
                }

                is Remove<T> -> {
                    when (sizing) {
                        is SizeFill -> fillChildren.removeAt(modification.index)
                        is SizeBase -> baseChildren.removeAt(modification.index)
                        is ContentWrap -> wrapChildren.removeAt(modification.index)
                    }
                    allChildren.removeAt(modification.index)
                }

                is Update<*, *> -> {
                    val child = mapper(modification.value as RS)
                    child.parent = this
                    allChildren[modification.index] = StackNode(child, sizing, Justify.Start)
                    when (sizing) {
                        is SizeFill -> fillChildren[modification.index] = StackNode(child, sizing, Justify.Start)
                        is SizeBase -> baseChildren[modification.index] = StackNode(child, sizing, Justify.Start)
                        is ContentWrap -> wrapChildren[modification.index] = StackNode(child, sizing, Justify.Start)
                    }
                }
            }
            dirty = true
        }
    }

}