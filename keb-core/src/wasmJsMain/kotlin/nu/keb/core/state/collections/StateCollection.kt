package nu.keb.core.state.collections

import nu.keb.core.state.ReadableState

sealed class ListStateChange<T>(val list: MutableStateList<T>)

class Add<T>(list: MutableStateList<T>, val value: T, val index: Int? = null) : ListStateChange<T>(list)
class Remove<T>(list: MutableStateList<T>, val value: T, val index: Int) : ListStateChange<T>(list)
class Update<T>(list: MutableStateList<T>, val oldValue: T, val index: Int, val newValue: T) : ListStateChange<T>(list)
class Clear<T>(list: MutableStateList<T>): ListStateChange<T>(list)
class Value<T>(list: MutableStateList<T>) : ListStateChange<T>(list)

interface MutableStateCollection<E>: ReadableState<MutableStateCollection<E>> {
    val size: ReadableState<Int>

    fun contains(element: E): ReadableState<Boolean>

    fun contains(element: ReadableState<E>): ReadableState<Boolean>

    fun containsAll(elements: Collection<E>): ReadableState<Boolean>

    fun containsAll(elements: MutableStateCollection<E>): ReadableState<Boolean>

    fun exclude(elements: MutableStateCollection<E>): MutableStateCollection<E>

    fun intersection(elements: MutableStateCollection<E>): MutableStateCollection<E>

    fun union(elements: MutableStateCollection<E>): MutableStateCollection<E>

    fun isEmpty(): ReadableState<Boolean>

    fun statelessCollection(): Collection<E>

    fun add(element: E): Boolean

    fun addAll(elements: Collection<E>): Boolean

    fun clear()

    fun remove(element: E): Boolean

    fun removeAll(elements: Collection<E>): Boolean

    fun retainAll(elements: Collection<E>): Boolean

    fun listenOnChange(listener: (ListStateChange<E>) -> Unit): () -> Unit

    operator fun get(index: Int): ReadableState<E>

    fun indexOf(element: E): ReadableState<Int>

    fun lastIndexOf(element: E): ReadableState<Int>
}

interface MutableStateList<E> : MutableStateCollection<E> {
    fun add(index: Int, element: E)

    fun addAll(index: Int, elements: Collection<E>): Boolean

    fun removeAt(index: Int): E

    operator fun set(index: Int, element: E): E

    fun inject(index: Int, elements: MutableStateList<E>): MutableStateList<E>
}

sealed class MapChangeEvent<K,V>(val rawMap: Map<K, V>) {
    class Put<K, V>(rawMap: Map<K, V>, val key: K, val value: V) : MapChangeEvent<K, V>(rawMap)
    class Remove<K, V>(rawMap: Map<K, V>, val key: K) : MapChangeEvent<K, V>(rawMap)
    class Clear<K, V>(rawMap: Map<K, V>) : MapChangeEvent<K, V>(rawMap)
    class Value<K, V>(rawMap: Map<K, V>) : MapChangeEvent<K, V>(rawMap)
}

interface MutableStateMap<K, V>: ReadableState<MapChangeEvent<K,V>> {
    val size: ReadableState<Int>

    operator fun set(key: K, value: V)

    operator fun get(key: K): ReadableState<V?>

    fun put(key: K, value: V): V?

    fun remove(key: K): V?

    fun clear()

    fun containsKey(key: K): ReadableState<Boolean>

}