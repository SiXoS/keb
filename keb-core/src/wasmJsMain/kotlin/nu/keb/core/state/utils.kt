package nu.keb.core.state

fun <T, R> ReadableState<T>.map(mapper: (from: T) -> R): ReadableState<R> {
    return MappedState(this, mapper)
}

fun <T, R> ReadableState<T>.flatMap(mapper: (from: T) -> ReadableState<R>): ReadableState<R> {
    var currentMappedState = mapper.invoke(this.getValue())
    var resultState = RefState(currentMappedState.getValue())
    var currentMappedStateUnsubscriber: (() -> Unit)? = null
    this.listen { inp ->
        currentMappedState = mapper.invoke(inp)
        currentMappedStateUnsubscriber?.invoke()
        currentMappedStateUnsubscriber = currentMappedState.listen { out -> resultState.value = out }
    }
    return resultState
}

fun <T> ReadableState<T>.mapToString(): ReadableState<String> {
    return this.map { it.toString() }
}

fun <T1, T2, R> states(s1: ReadableState<T1>, s2: ReadableState<T2>, mapper: (t1: T1, t2: T2) -> R): ReadableState<R> {
    val stateMapper = { mapper(s1.getValue(), s2.getValue()) }
    return States(stateMapper, listOf(s1, s2))
}

fun <T1, T2, T3, R> states(s1: ReadableState<T1>, s2: ReadableState<T2>, s3: ReadableState<T3>, mapper: (t1: T1, t2: T2, t3: T3) -> R): ReadableState<R> {
    val stateMapper = { mapper(s1.getValue(), s2.getValue(), s3.getValue()) }
    return States(stateMapper, listOf(s1, s2, s3))
}

fun <T1, T2, T3, T4, R> states(s1: ReadableState<T1>, s2: ReadableState<T2>, s3: ReadableState<T3>, s4: ReadableState<T4>, mapper: (t1: T1, t2: T2, t3: T3, t4: T4) -> R): ReadableState<R> {
    val stateMapper = { mapper(s1.getValue(), s2.getValue(), s3.getValue(), s4.getValue()) }
    return States(stateMapper, listOf(s1, s2, s3, s4))
}

fun <T1, T2, T3, T4, T5, R> states(s1: ReadableState<T1>, s2: ReadableState<T2>, s3: ReadableState<T3>, s4: ReadableState<T4>, s5: ReadableState<T5>, mapper: (t1: T1, t2: T2, t3: T3, t4: T4, t5: T5) -> R): ReadableState<R> {
    val stateMapper = { mapper(s1.getValue(), s2.getValue(), s3.getValue(), s4.getValue(), s5.getValue()) }
    return States(stateMapper, listOf(s1, s2, s3, s4, s5))
}

fun <T1, T2, T3, T4, T5, T6, R> states(s1: ReadableState<T1>, s2: ReadableState<T2>, s3: ReadableState<T3>, s4: ReadableState<T4>, s5: ReadableState<T5>, s6: ReadableState<T6>, mapper: (t1: T1, t2: T2, t3: T3, t4: T4, t5: T5, t6: T6) -> R): ReadableState<R> {
    val stateMapper = { mapper(s1.getValue(), s2.getValue(), s3.getValue(), s4.getValue(), s5.getValue(), s6.getValue()) }
    return States(stateMapper, listOf(s1, s2, s3, s4, s5, s6))
}

fun <T> ReadableState<Boolean>.ifElse(trueCase: T, elseCase: T): ReadableState<T> = this.map {
    if (it) { trueCase } else { elseCase }
}

fun ReadableState<Boolean>.and(other: ReadableState<Boolean>): ReadableState<Boolean> = states(this, other) { b1, b2 -> b1 && b2  }

infix fun ReadableState<Boolean>.or(other: ReadableState<Boolean>) = states(this, other) { b1, b2 -> b1 || b2  }

operator fun ReadableState<Boolean>.not() = map { !it }

operator fun ReadableState<String>.plus(other: ReadableState<String>): ReadableState<String> {
    return if (this is Strings) {
        this.add(other)
    } else if (other is Strings) {
        other.addFirst(this)
    } else {
        Strings().add(this).add(other)
    }
}
