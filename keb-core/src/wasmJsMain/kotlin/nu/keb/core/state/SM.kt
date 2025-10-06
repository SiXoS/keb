package nu.keb.core.state

open class SM<K,T>(): MutableMap<K,T> {

    private val delegate = LinkedHashMap<K, T>()
    private var listenerId = 0
    private val listeners = mutableMapOf<Int, (key: K, value: T?) -> Unit>()

    override val size: Int
        get() = delegate.size
    override val keys: MutableSet<K>
        get() = SS(this, delegate.keys)
    override val values: MutableCollection<T>
        get() = delegate.values
    override val entries: MutableSet<MutableMap.MutableEntry<K, T>>
        get() = SSE(this, delegate.entries)

    fun listen(listener: (key: K, value: T?) -> Unit): () -> Unit {
        val thisId = listenerId++
        listeners.put(thisId, listener)
        return { listeners.remove(thisId) }
    }

    internal fun modified(k: K, value: T?): T? {
        listeners.forEach { it.value.invoke(k, value) }
        return value
    }

    override fun put(key: K, value: T): T? {
        val temp = delegate.put(key, value)
        modified(key, value)
        return temp
    }

    override fun remove(key: K): T? {
        val temp = delegate.remove(key)
        modified(key, null)
        return temp
    }

    override fun putAll(from: Map<out K, T>) {
        delegate.putAll(from)
        from.entries.forEach { (k, v) -> modified(k, v) }
    }

    override fun clear() {
        val allKeys = delegate.keys.toSet()
        delegate.clear()
        allKeys.forEach { modified(it, null) }
    }

    override fun isEmpty(): Boolean {
        return delegate.isEmpty()
    }

    override fun containsKey(key: K) = delegate.containsKey(key)

    override fun containsValue(value: T) = delegate.containsValue(value)

    override fun get(key: K) = delegate[key]
}

private class SS<K, V>(val parentMap: SM<K, V>, val delegate: MutableSet<K>): AbstractMutableSet<K>() {
    override fun add(element: K) = throw UnsupportedOperationException()

    override fun addAll(elements: Collection<K>) = throw UnsupportedOperationException()

    override fun clear() = parentMap.clear()

    override fun iterator() = SMutableIterator(parentMap, delegate.iterator())

    override fun remove(element: K) = parentMap.remove(element) != null

    override fun removeAll(elements: Collection<K>): Boolean {
        return elements.any { remove(it) }
    }

    override fun retainAll(elements: Collection<K>): Boolean {
        return super.retainAll(elements)
    }

    override fun contains(element: K) = delegate.contains(element)

    override fun containsAll(elements: Collection<K>) = delegate.containsAll(elements)

    override fun isEmpty() = delegate.isEmpty()

    override val size: Int
        get() = delegate.size
}

private class SMutableIterator<K, V>(val parentMap: SM<K, V>, val delegate: MutableIterator<K>): MutableIterator<K> {
    private var current: K? = null
    override fun remove() {
        delegate.remove()
        parentMap.modified(current!!, null)
    }

    override fun hasNext() = delegate.hasNext()

    override fun next(): K {
        current = delegate.next()
        return current!!
    }
}

private class SSE<K, V>(val parentMap: SM<K, V>, val delegate: MutableSet<MutableMap.MutableEntry<K, V>>): AbstractMutableSet<MutableMap.MutableEntry<K, V>>() {
    override fun add(element: MutableMap.MutableEntry<K, V>) = throw UnsupportedOperationException()

    override fun addAll(elements: Collection<MutableMap.MutableEntry<K, V>>) = throw UnsupportedOperationException()

    override fun clear() = parentMap.clear()

    override fun iterator() = SEMutableIterator(parentMap, delegate.iterator())

    override fun remove(element: MutableMap.MutableEntry<K, V>) = parentMap.remove(element.key) != null

    override fun removeAll(elements: Collection<MutableMap.MutableEntry<K, V>>): Boolean {
        return elements.any { remove(it) }
    }

    override fun retainAll(elements: Collection<MutableMap.MutableEntry<K, V>>): Boolean {
        return super.retainAll(elements)
    }

    override fun contains(element: MutableMap.MutableEntry<K, V>) = delegate.contains(element)

    override fun containsAll(elements: Collection<MutableMap.MutableEntry<K, V>>) = delegate.containsAll(elements)

    override fun isEmpty() = delegate.isEmpty()

    override val size: Int
        get() = delegate.size
}


private class SEMutableIterator<K, V>(val parentMap: SM<K, V>, val delegate: MutableIterator<MutableMap.MutableEntry<K, V>>): MutableIterator<MutableMap.MutableEntry<K, V>> {
    private var current: MutableMap.MutableEntry<K, V>? = null
    override fun remove() {
        delegate.remove()
        parentMap.modified(current!!.key, null)
    }

    override fun hasNext() = delegate.hasNext()

    override fun next(): MutableMap.MutableEntry<K, V> {
        current = delegate.next()
        return current!!
    }
}