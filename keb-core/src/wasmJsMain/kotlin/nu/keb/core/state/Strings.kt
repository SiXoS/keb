package nu.keb.core.state

class Strings(): ReadableState<String> {

    private val outState: SString = SString("")
    private val states = ArrayList<ReadableState<String>>()

    fun add(state: ReadableState<String>): Strings {
        states.add(state)
        state.listen { update() }
        return this
    }

    fun addFirst(state: ReadableState<String>): Strings {
        states.add(state)
        state.listen { update() }
        return this
    }

    fun update() {
        outState.value = states.joinToString("") { it.getValue() }
    }

    override fun getValue(): String {
        return outState.getValue()
    }

    override fun listen(onModify: (String) -> Unit): () -> Unit {
        return outState.listen(onModify)
    }
}