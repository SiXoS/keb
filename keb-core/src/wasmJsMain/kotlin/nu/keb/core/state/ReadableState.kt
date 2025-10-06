package nu.keb.core.state

interface ReadableState<T> {

    fun getValue(): T

    fun listen(onModify: (T) -> Unit): () -> Unit

}