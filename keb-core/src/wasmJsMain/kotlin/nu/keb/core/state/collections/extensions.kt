package nu.keb.core.state.collections

import nu.keb.core.state.ReadableState
import nu.keb.core.state.SInt
import nu.keb.core.state.SL
import nu.keb.core.state.map

fun <E> MutableStateCollection<E>.count(predicate: (E) -> Boolean): ReadableState<Int> {
    val count = SInt(0)
    this.listenOnChange { change ->
        when (change) {
            is Add<E> -> {
                if (predicate.invoke(change.value)) {
                    count.value = count.value + 1
                }
            }
            is Clear<E> -> {
                count.value = 0
            }
            is Remove<E> -> {
                if (predicate.invoke(change.value)) {
                    count.value = count.value - 1
                }
            }
            is Update<E> -> {
                if (predicate.invoke(change.oldValue) && !predicate.invoke(change.newValue)) {
                    count.value = count.value - 1
                } else if (!predicate.invoke(change.oldValue) && predicate.invoke(change.newValue)) {
                    count.value = count.value + 1
                }
            }
            is Value<E> -> {
                count.value = change.list.statelessCollection().count { predicate.invoke(it) }
            }
        }
    }
    return count
}

fun <E> MutableStateCollection<E>.all(predicate: (E) -> Boolean): ReadableState<Boolean> {
    return this.count(predicate).map { this.size.getValue() == it }
}

fun <E> MutableStateCollection<E>.any(predicate: (E) -> Boolean): ReadableState<Boolean> {
    return this.count(predicate).map { it > 0 }
}

fun <E> MutableStateCollection<E>.none(predicate: (E) -> Boolean): ReadableState<Boolean> {
    return this.count(predicate).map { it == 0 }
}

fun <T,R> MutableStateCollection<T>.mapValues(mapper: (T) -> R): MutableStateCollection<R> {
    val newMap = SL<R>()
    this.listenOnChange { change ->
        when (change) {
            is Add<T> -> {
                if (change.index != null) {
                    newMap.add(change.index, mapper.invoke(change.value))
                } else {
                    newMap.add(mapper.invoke(change.value))
                }
            }
            is Clear<T> -> {
                newMap.clear()
            }
            is Remove<T> -> {
                newMap.removeAt(change.index)
            }
            is Update<T> -> {
                newMap[change.index] = mapper.invoke(change.newValue)
            }
            is Value<T> -> {
                newMap.addAll(this.statelessCollection().map { mapper.invoke(it) })
            }
        }
    }
    return newMap
}
