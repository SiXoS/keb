package nu.keb.core.state

class States<R>(val mapper: () -> R, states: List<ReadableState<*>>): ReadableState<R> {

    var value: R = mapper()
    var listenerId = 0
    val listeners = mutableMapOf<Int, (R) -> Unit>()

    init {
        states.forEach { it.listen {
            value = mapper()
            listeners.values.forEach { it.invoke(value) }
        } }
    }

    override fun getValue(): R {
        return value
    }

    override fun listen(onModify: (R) -> Unit): () -> Unit {
        val id = listenerId++
        listeners[id] = onModify
        onModify(value)
        return { listeners.remove(id) }
    }
}