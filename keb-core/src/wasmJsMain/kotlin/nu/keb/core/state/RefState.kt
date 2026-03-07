package nu.keb.core.state

class RefState<T>(value: T): ReadableState<T> {
    var value: T = value
        set(value) {
            if (field != value) {
                field = value
                notifyListeners()
            }
        }
    var listenerId = 0
    val listeners = HashMap<Int, (T) -> Unit>()

    override fun getValue(): T = value

    private fun notifyListeners() {
        listeners.values.forEach { it.invoke(value) }
    }

    override fun listen(onModify: (T) -> Unit): () -> Unit {
        val id = listenerId++
        listeners[id] = onModify
        onModify(value)
        return { listeners.remove(id) }
    }
}