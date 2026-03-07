package nu.keb.core.utils

fun <T> Iterable<Iterable<T>>.asFlattened() = FlattenedIterable(this)

class FlattenedIterable<T>(val nested: Iterable<Iterable<T>>): Iterable<T> {
    override fun iterator(): Iterator<T> {
        return FlattenedIterator(nested)
    }
}

class FlattenedIterator<T>(nested: Iterable<Iterable<T>>): Iterator<T> {

    val outerIterator = nested.iterator()
    var currentIterator: Iterator<T>? = null

    override fun next(): T {
        if (!hasNext()) throw NoSuchElementException()
        return currentIterator!!.next()
    }

    override fun hasNext(): Boolean {
        if (currentIterator == null) {
            if (outerIterator.hasNext()) {
                currentIterator = outerIterator.next().iterator()
            } else {
                return false
            }
        }
        while (!currentIterator!!.hasNext() && outerIterator.hasNext()) {
            currentIterator = outerIterator.next().iterator()
        }
        return currentIterator!!.hasNext()
    }
}