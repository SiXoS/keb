package nu.keb.core.state

class MappedState<T,I>(parentState: ReadableState<I>, val mapper: (input: I) -> T): ReadableState<T> {
    var listenerId = 0
    val listeners = mutableMapOf<Int, (T) -> Unit>()
    var value: T = mapper.invoke(parentState.getValue())

    init {
        parentState.listen { input ->
            value = mapper.invoke(input)
            listeners.values.forEach { it.invoke(value) }
        }
    }

    override fun getValue(): T {
        return value
    }

    override fun listen(onModify: (T) -> Unit): () -> Unit {
        val id = listenerId++
        listeners[id] = onModify
        onModify(value)
        return { listeners.remove(id) }
    }

}