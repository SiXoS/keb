package nu.keb.core.utils

class SingletonList<out T>(val element: T): List<T> {
    override val size: Int
        get() = 1

    override fun isEmpty(): Boolean {
        return false
    }

    override fun contains(element: @UnsafeVariance T) = this.element == element

    override fun iterator() = SingletonIterator(element)

    override fun containsAll(elements: Collection<@UnsafeVariance T>) = elements.all { this.contains(it) }

    override fun get(index: Int): T {
        if (index == 0) {
            return element
        }
        throw IndexOutOfBoundsException("Index: $index, Size: $size")
    }

    override fun indexOf(element: @UnsafeVariance T) = if (this.element == element) 0 else -1

    override fun lastIndexOf(element: @UnsafeVariance T) = indexOf(element)

    override fun listIterator() = SingletonIterator(element)

    override fun listIterator(index: Int): ListIterator<T> {
        if (index == 0) {
            return SingletonIterator(element)
        }
        throw IndexOutOfBoundsException("Index: $index, Size: $size")
    }

    override fun subList(fromIndex: Int, toIndex: Int): List<T> {
        if (fromIndex == 0 && toIndex == 1) {
            return this
        }
        throw IndexOutOfBoundsException("fromIndex: $fromIndex, toIndex: $toIndex, Size: $size")
    }
}

class SingletonIterator<out T>(val element: T) : ListIterator<T> {
    var index = -1
    override fun next(): T {
        if (!hasNext()) throw NoSuchElementException()
        index++
        return element
    }

    override fun hasNext(): Boolean {
        return index == -1
    }

    override fun hasPrevious(): Boolean {
        return false
    }

    override fun previous(): T {
        throw NoSuchElementException()
    }

    override fun nextIndex(): Int {
        return index + 1
    }

    override fun previousIndex(): Int {
        return -1
    }
}