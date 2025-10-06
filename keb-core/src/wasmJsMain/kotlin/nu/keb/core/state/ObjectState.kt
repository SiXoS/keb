package nu.keb.core.state

import nu.keb.core.utils.Cloneable

interface ObjectState<T: Cloneable<T>, S: ObjectState<T, S>>: ReadableState<T>, Cloneable<S> {

    fun updateFrom(source: T)

}