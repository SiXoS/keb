package nu.keb.core.state

sealed interface ListStateChange<T>

data class Add<T, RS: ReadableState<T>>(val value: RS, val index: Int? = null) : ListStateChange<T>
data class Remove<T>(val index: Int) : ListStateChange<T>
data class Update<T, RS: ReadableState<T>>(val index: Int, val value: RS) : ListStateChange<T>
class Clear<T>(): ListStateChange<T>

class SL<T, P: ReadableState<T>>(initialCapacity: Int = 10): MutableList<P> {

    private val delegate = ArrayList<P>(initialCapacity)
    private var listenerId = 0
    private val listeners = HashMap<Int, (ListStateChange<T>) -> Unit>()

    constructor(elements: Collection<P>): this(elements.size) {
        delegate.addAll(elements)
    }

    constructor(vararg elements: P): this(elements.size) {
        elements.forEach { delegate.add(it) }
    }

    fun listen(listener: (ListStateChange<T>) -> Unit): () -> Unit {
        val thisId = listenerId++
        listeners.put(thisId, listener)
        return { listeners.remove(thisId) }
    }

    override val size: Int
        get() = delegate.size

    fun modified(listStateChange: ListStateChange<T>) {
        listeners.values.forEach { it(listStateChange) }
    }

    override fun isEmpty() = delegate.isEmpty()

    override fun contains(element: P) = delegate.contains(element)

    override fun containsAll(elements: Collection<P>): Boolean {
        return elements.all { contains(it) }
    }

    override fun get(index: Int) = delegate[index]

    override fun indexOf(element: P) = delegate.indexOf(element)

    override fun lastIndexOf(element: P) = delegate.lastIndexOf(element)

    override fun iterator(): MutableIterator<P> = SML(this)

    override fun add(element: P): Boolean {
        val temp = delegate.add(element)
        modified(Add(element))
        return temp
    }

    override fun remove(element: P): Boolean {
        val index = delegate.indexOf(element)
        return if (index == -1) {
            false
        } else {
            delegate.removeAt(index)
            modified(Remove(index))
            return true
        }
    }

    override fun addAll(elements: Collection<P>): Boolean {
        val added = delegate.addAll(elements)
        elements.forEach { modified(Add(it)) }
        return added
    }

    override fun addAll(index: Int, elements: Collection<P>): Boolean {
        val added = delegate.addAll(index, elements)
        elements.forEach { modified(Add(it)) }
        return added
    }

    override fun removeAll(elements: Collection<P>) = elements.any { remove(it) }

    override fun retainAll(elements: Collection<P>) = throw UnsupportedOperationException()

    override fun clear() {
        delegate.clear()
        modified(Clear())
    }

    override fun set(index: Int, element: P): P {
        val temp = delegate.set(index, element)
        modified(Update(index, element))
        return temp
    }

    override fun add(index: Int, element: P) {
        delegate.add(index, element)
        modified(Add(element, index))
    }

    override fun removeAt(index: Int): P {
        val temp = delegate.removeAt(index)
        modified(Remove(index))
        return temp
    }

    override fun listIterator(): MutableListIterator<P> {
        return SML(this)
    }

    override fun listIterator(index: Int): MutableListIterator<P> {
        if (index < 0 || index >= size) {
            throw IndexOutOfBoundsException("Index: $index, Size: $size")
        }
        return SML(this, index)
    }

    override fun subList(fromIndex: Int, toIndex: Int): MutableList<P> {
        return SL(delegate.subList(fromIndex, toIndex))
    }
}

private class SML<T, RS: ReadableState<T>>(private val parent: SL<T, RS>, private var index: Int? = null): MutableListIterator<RS> {
    private var inRemovedState = false

    override fun add(element: RS) {
        parent.add(index ?: 0, element)
        index = nextIndex()
    }

    override fun hasNext(): Boolean {
        return index == null && !parent.isEmpty() || index != null && index!! < (parent.size - 1)
    }

    override fun next(): RS {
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

    override fun set(element: RS) {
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

    override fun previous(): RS {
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
}