package nu.keb.core.elements.computational

import nu.keb.core.state.SL
import nu.keb.core.elements.KNodeWithChildren
import nu.keb.core.state.SM
import nu.keb.core.utils.NodeCollection
import nu.keb.core.utils.NodeMap

fun <T, E> KNodeWithChildren<T>.kList(list: SL<E>, mapper: KNodeWithChildren<T>.(E) -> Unit) {
    this.addCollection { NodeCollection(list, mapper, it) }
}

fun <M, K, V> KNodeWithChildren<M>.kList(map: SM<K, V>, mapper: KNodeWithChildren<M>.(K, V) -> Unit)  {
    this.addCollection { NodeMap(map, mapper, it) }
}
