package nu.keb.core.utils

import nu.keb.core.elements.KElement
import nu.keb.core.elements.KNode
import nu.keb.core.elements.KNodeWithChildren
import nu.keb.core.state.SL
import nu.keb.core.state.SM
import nu.keb.core.state.collections.Add
import nu.keb.core.state.collections.Clear
import nu.keb.core.state.collections.MapChangeEvent
import nu.keb.core.state.collections.Remove
import nu.keb.core.state.collections.Update
import nu.keb.core.state.collections.Value

class NodeMap<M,K,V>(inputMap: SM<K,V>, mapper: KNodeWithChildren<M>.(K,V) -> Unit, private val targetNode: KNode, private val nodes: ArrayList<Pair<KNode, M?>> = ArrayList()): MutableList<Pair<KNode, M?>> by nodes {

    private val indexMap = HashMap<K, Int>()

    private inner class FakeNodeWithChildren(val index: Int?, val replace: Boolean): KNodeWithChildren<M> {
        override fun add(child: KElement, modifiers: M?) {
            val childNode = child.createNode(targetNode)
            val atIndex = index ?: nodes.size
            if (replace && index != null) {
                nodes.removeAt(atIndex)
            }
            nodes.add(atIndex, childNode to modifiers)
        }

        override fun addCollection(producer: (parent: KNode) -> List<Pair<KNode, M?>>) {
            TODO("Not yet implemented")
        }
    }

    init {
        inputMap.listen {
            when (it) {
                is MapChangeEvent.Clear<K, V> -> {
                    nodes.clear()
                    indexMap.clear()
                }
                is MapChangeEvent.Put<K, V> -> {
                    val listIndex = indexMap[it.key]
                    if (listIndex != null) {
                        mapper.invoke(FakeNodeWithChildren(listIndex, true), it.key, it.value)
                    } else {
                        mapper.invoke(FakeNodeWithChildren(null, false), it.key, it.value)
                        indexMap[it.key] = nodes.lastIndex
                    }
                }
                is MapChangeEvent.Remove<K, V> -> {
                    val listIndex = indexMap.remove(it.key)
                    if (listIndex != null) {
                        nodes.removeAt(listIndex)
                    }
                }
                is MapChangeEvent.Value<K, V> -> {
                    indexMap.clear()
                    nodes.clear()
                    for ((key, value) in it.rawMap) {
                        mapper.invoke(FakeNodeWithChildren(null, false), key, value)
                        indexMap[key] = nodes.lastIndex
                    }
                }
            }
            targetNode.markDirty()
        }
    }
}