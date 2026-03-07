package nu.keb.core.state

import nu.keb.core.utils.Cloneable

sealed class PrimitiveState<T, Self : PrimitiveState<T, Self>>(value: T) : ReadableState<T>, Cloneable<Self> {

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

    override fun toString(): String {
        return "S{$value}"
    }

    fun updateFrom(other: Self) {
        value = other.value
    }

}

class SString(value: String) : PrimitiveState<String, SString>(value) {
    override fun clone(): SString {
        return SString(value)
    }
}

class SInt(value: Int) : PrimitiveState<Int, SInt>(value) {
    override fun clone(): SInt {
        return SInt(value)
    }
}

class SLong(value: Long) : PrimitiveState<Long, SLong>(value) {
    override fun clone(): SLong {
        return SLong(value)
    }
}

class SBoolean(value: Boolean) : PrimitiveState<Boolean, SBoolean>(value) {
    override fun clone(): SBoolean {
        return SBoolean(value)
    }

    fun toggle() {
        value = !value
    }
}

class SFloat(value: Float) : PrimitiveState<Float, SFloat>(value) {
    override fun clone(): SFloat {
        return SFloat(value)
    }
}

class SDouble(value: Double) : PrimitiveState<Double, SDouble>(value) {
    override fun clone(): SDouble {
        return SDouble(value)
    }
}

class SOString(value: String?) : PrimitiveState<String?, SOString>(value) {
    override fun clone(): SOString {
        return SOString(value)
    }
}

class SOInt(value: Int?) : PrimitiveState<Int?, SOInt>(value) {
    override fun clone(): SOInt {
        return SOInt(value)
    }
}

class SOLong(value: Long?) : PrimitiveState<Long?, SOLong>(value) {
    override fun clone(): SOLong {
        return SOLong(value)
    }
}

class SOBoolean(value: Boolean?) : PrimitiveState<Boolean?, SOBoolean>(value) {
    override fun clone(): SOBoolean {
        return SOBoolean(value)
    }
}

class SOFloat(value: Float?) : PrimitiveState<Float?, SOFloat>(value) {
    override fun clone(): SOFloat {
        return SOFloat(value)
    }
}

class SODouble(value: Double?) : PrimitiveState<Double?, SODouble>(value) {
    override fun clone(): SODouble {
        return SODouble(value)
    }
}

class NullableState<T : Cloneable<T>, O : ObjectState<T, O>, NS: NullableState<T, O, NS, P>, P : PrimitiveState<O?, NS>>(objectState: O?) :
    PrimitiveState<O?, NS>(objectState) {

    fun isSetState(): ReadableState<Boolean> {
        return this.map { it != null }
    }

    override fun clone(): NS {
        @Suppress("UNCHECKED_CAST")
        return NullableState<T, O, NS, P>(value?.clone()) as NS
    }

}