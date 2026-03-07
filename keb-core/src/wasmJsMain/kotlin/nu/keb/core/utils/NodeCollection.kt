package nu.keb.core.utils

import nu.keb.core.elements.KElement
import nu.keb.core.elements.KNode
import nu.keb.core.elements.KNodeWithChildren
import nu.keb.core.state.SL
import nu.keb.core.state.collections.Add
import nu.keb.core.state.collections.Clear
import nu.keb.core.state.collections.Remove
import nu.keb.core.state.collections.Update
import nu.keb.core.state.collections.Value

class NodeCollection<I,T>(inputList: SL<I>, mapper: KNodeWithChildren<T>.(I) -> Unit, private val targetNode: KNode, private val nodes: ArrayList<Pair<KNode, T?>> = ArrayList()): MutableList<Pair<KNode, T?>> by nodes {

    private inner class FakeNodeWithChildren(val index: Int?, val replace: Boolean): KNodeWithChildren<T> {
        override fun add(child: KElement, modifiers: T?) {
            val childNode = child.createNode(targetNode)
            val atIndex = index ?: nodes.size
            if (replace && index != null) {
                nodes.removeAt(atIndex)
            }
            nodes.add(atIndex, childNode to modifiers)
        }

        override fun addCollection(producer: (parent: KNode) -> List<Pair<KNode, T?>>) {
            TODO("Not yet implemented")
        }
    }

    init {
        inputList.listenOnChange {
            when (it) {
                is Add<I> -> {
                    mapper.invoke(FakeNodeWithChildren(it.index, false), it.value)
                }
                is Clear<I> -> {
                    nodes.clear()
                }
                is Remove<I> -> {
                    nodes.removeAt(it.index)
                }
                is Update<I> -> {
                    mapper.invoke(FakeNodeWithChildren(it.index, true), it.newValue)
                }
                is Value<I> -> {
                    for (elem in it.list.statelessCollection()) {
                        mapper.invoke(FakeNodeWithChildren(null, false), elem)
                    }
                }
            }
            targetNode.markDirty()
        }
    }
}