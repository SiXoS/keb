package nu.keb.core.state

import nu.keb.core.state.collections.MapChangeEvent
import nu.keb.core.state.collections.MutableStateMap

open class SM<K,V>(original: Map<K, V>? = null): MutableStateMap<K,V> {
    override val size = SInt(0)
    private var listenerId = 0
    private val delegate = if (original != null) LinkedHashMap<K, V>(original) else LinkedHashMap<K, V>()
    private val listeners = HashMap<Int, (MapChangeEvent<K,V>) -> Unit>()

    constructor(vararg pairs: Pair<K,V>): this(pairs.toMap())
    constructor(list: Collection<V>, keyMapper: (V) -> K): this(list.associateBy(keyMapper))

    override fun getValue(): MapChangeEvent<K, V> {
        return MapChangeEvent.Value<K,V>(delegate)
    }

    override fun listen(onModify: (MapChangeEvent<K, V>) -> Unit): () -> Unit {
        val thisId = listenerId++
        listeners.put(thisId, onModify)
        onModify(getValue())
        return { listeners.remove(thisId) }
    }

    private fun modified(event: MapChangeEvent<K,V>) {
        listeners.forEach { it.value.invoke(event) }
    }

    override fun set(key: K, value: V) {
        delegate[key] = value
        modified(MapChangeEvent.Put(delegate, key, value))
    }

    override fun get(key: K) = map { it.rawMap[key] }

    override fun put(key: K, value: V): V? {
        val oldValue = delegate.put(key, value)
        modified(MapChangeEvent.Put(delegate, key, value))
        return oldValue
    }

    override fun remove(key: K): V? {
        val oldValue = delegate.remove(key)
        modified(MapChangeEvent.Remove(delegate, key))
        return oldValue
    }

    override fun clear() {
        delegate.clear()
        modified(MapChangeEvent.Clear(delegate))
    }

    override fun containsKey(key: K) = map { it.rawMap.containsKey(key) }

    fun clone(): SM<K,V> {
        return SM<K,V>(LinkedHashMap(delegate))
    }

    fun updateFrom(from: SM<K,V>) {
        delegate.clear()
        delegate.putAll(from.delegate)
        modified(MapChangeEvent.Value<K,V>(this.delegate))
    }
}