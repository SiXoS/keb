package nu.keb.core.state

import nu.keb.core.state.collections.Add
import nu.keb.core.state.collections.Clear
import nu.keb.core.state.collections.ListStateChange
import nu.keb.core.state.collections.MutableStateCollection
import nu.keb.core.state.collections.MutableStateList
import nu.keb.core.state.collections.Remove
import nu.keb.core.state.collections.Update
import nu.keb.core.state.collections.Value

open class SL<T>(initialCapacity: Int = 10): MutableStateList<T> {

    private val delegate = ArrayList<T>(initialCapacity)
    private val stateSize = SInt(0)
    private var listenerId = 0
    private val changeListeners = HashMap<Int, (ListStateChange<T>) -> Unit>()
    private val listeners = HashMap<Int, (MutableStateList<T>) -> Unit>()

    constructor(elements: Collection<T>): this(elements.size) {
        delegate.addAll(elements)
    }

    constructor(vararg elements: T): this(elements.size) {
        elements.forEach { delegate.add(it) }
    }

    fun clone() = SL(delegate)

    fun updateFrom(other: SL<T>) {
        clear()
        addAll(other.statelessCollection())
    }

    override fun getValue(): MutableStateCollection<T> {
        return this
    }

    override fun listen(listener: (MutableStateCollection<T>) -> Unit): () -> Unit {
        val thisId = listenerId++
        listeners.put(thisId, listener)
        listener(this)
        return { listeners.remove(thisId) }
    }

    override fun listenOnChange(listener: (ListStateChange<T>) -> Unit): () -> Unit {
        val thisId = listenerId++
        changeListeners.put(thisId, listener)
        listener(Value(this))
        return { changeListeners.remove(thisId) }
    }

    override val size: ReadableState<Int>
        get() = stateSize

    fun modified(listStateChange: ListStateChange<T>) {
        stateSize.value = delegate.size
        changeListeners.values.forEach { it(listStateChange) }
    }

    fun removeFirstIf(predicate: (T) -> Boolean): T? {
        var indexToRemove = -1
        for ((index, t) in delegate.withIndex()) {
            if (predicate(t)) {
                indexToRemove = index
            }
        }
        if (indexToRemove != -1) {
            val oldVal = delegate.removeAt(indexToRemove)
            modified(Remove(this, oldVal, indexToRemove))
            return oldVal
        }
        return null
    }

    override fun isEmpty() = stateSize.map { it == 0 }

    override fun statelessCollection(): Collection<T> {
        return delegate
    }

    override fun contains(element: T): ReadableState<Boolean> = map { this.delegate.contains(element) }
    override fun contains(element: ReadableState<T>): ReadableState<Boolean> {
        return states(element, this) { el, ls -> this.delegate.contains(el) }
    }

    override fun containsAll(elements: Collection<T>) = map { this.delegate.containsAll(elements) }
    override fun containsAll(elements: MutableStateCollection<T>): ReadableState<Boolean> {
        return states(elements, this) { other, self -> delegate.containsAll(other.statelessCollection())  }
    }

    override fun exclude(elements: MutableStateCollection<T>): MutableStateCollection<T> {
        TODO("Not yet implemented")
    }

    override fun intersection(elements: MutableStateCollection<T>): MutableStateCollection<T> {
        TODO("Not yet implemented")
    }

    override fun union(elements: MutableStateCollection<T>): MutableStateCollection<T> {
        TODO("Not yet implemented")
    }

    override fun get(index: Int) = map { this.delegate[index] }

    override fun indexOf(element: T) = map { this.delegate.indexOf(element) }

    override fun lastIndexOf(element: T) = map { this.delegate.indexOf(element) }
    override fun inject(
        index: Int,
        elements: MutableStateList<T>,
    ): MutableStateList<T> {
        TODO("Not yet implemented")
    }

    override fun add(element: T): Boolean {
        val temp = delegate.add(element)
        modified(Add(this, element))
        return temp
    }

    override fun remove(element: T): Boolean {
        val index = delegate.indexOf(element)
        return if (index == -1) {
            false
        } else {
            val oldValue = delegate.removeAt(index)
            modified(Remove(this, oldValue, index))
            return true
        }
    }

    override fun addAll(elements: Collection<T>): Boolean {
        val added = delegate.addAll(elements)
        elements.forEach { modified(Add(this, it)) }
        return added
    }

    override fun addAll(index: Int, elements: Collection<T>): Boolean {
        val added = delegate.addAll(index, elements)
        elements.forEach { modified(Add(this, it)) }
        return added
    }

    override fun removeAll(elements: Collection<T>) = elements.any { remove(it) }

    override fun retainAll(elements: Collection<T>) = throw UnsupportedOperationException()

    override fun clear() {
        delegate.clear()
        modified(Clear(this))
    }

    override fun set(index: Int, element: T): T {
        val temp = delegate.set(index, element)
        modified(Update(this, temp, index, element))
        return temp
    }

    override fun add(index: Int, element: T) {
        delegate.add(index, element)
        modified(Add(this, element, index))
    }

    override fun removeAt(index: Int): T {
        val temp = delegate.removeAt(index)
        modified(Remove(this, temp, index))
        return temp
    }

}
/*
private class SML<T>(private val parent: SL<T>, private var index: Int? = null): MutableListIterator<T> {
    private var inRemovedState = false

    override fun add(element: T) {
        parent.add(index ?: 0, element)
        index = nextIndex()
    }

    override fun hasNext(): Boolean {
        return index == null && !parent.isEmpty() || index != null && index!! < (parent.size - 1)
    }

    override fun next(): T {
        if (!hasNext()) {
            throw NoSuchElementException()
        }
        inRemovedState = false
        index = nextIndex()
        return parent[index!!]
    }

    override fun remove() {
        inRemovedState = true
        parent.removeAt(index!!)
    }

    override fun set(element: T) {
        if(inRemovedState) {
            throw IllegalStateException("Cannot set a removed element")
        }
        parent[index!!] = element
    }

    override fun hasPrevious(): Boolean {
        return (index ?: 0) > 0
    }

    override fun nextIndex(): Int {
        return if (inRemovedState) {
            index!!
        } else if (index == null) {
            0
        } else {
            index!! + 1
        }
    }

    override fun previous(): T {
        if (!hasPrevious()) {
            throw NoSuchElementException()
        }
        index = previousIndex()
        inRemovedState = false
        return parent[index!!]
    }

    override fun previousIndex(): Int {
        return if (index == null) { -1 } else { index!! - 1 }
    }
}*/