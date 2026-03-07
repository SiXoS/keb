package nu.keb.core.state.collections

import nu.keb.core.state.ReadableState

interface StateMap<K, V> {

    val stateSize: ReadableState<Int>

    fun containsKey(key: K): ReadableState<Boolean>

    operator fun get(key: K): ReadableState<V?>

    operator fun set(key: K, value: V): V?

    fun getOrDefault(key: K, defaultValue: V): ReadableState<V>

    fun isEmpty(): ReadableState<Boolean>

}