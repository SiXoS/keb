package nu.keb.core.elements.parameters

import nu.keb.core.state.ReadableState

private var parameterId = 0

class ParameterValue<T> private constructor(
    baseValue: T,
    val hoverState: ReadableState<Boolean>,
    val onModified: (() -> Unit)? = null,
    var inheritedUnsubscribe: (() -> Unit)?,
) : ReadableState<T> {

    constructor(baseValue: T, hoverState: ReadableState<Boolean>, onModified: (() -> Unit)? = null) : this(baseValue, hoverState, onModified, null)

    constructor(inheritedFrom: ReadableState<T>, hoverState: ReadableState<Boolean>, onModified: (() -> Unit)? = null) : this(
        inheritedFrom.getValue(), hoverState, onModified, null
    ) {
        inheritedUnsubscribe = inheritedFrom.listen { newValue -> baseValue = newValue }
    }

    val id = ++parameterId
    var baseValue = baseValue
        private set(newValue) {
            field = newValue
            update()
        }
    var hoverUnsubscribe: (() -> Unit)? = null
    var hoverValue: T? = null
        set(newValue) {
            field = newValue
            if (newValue != null) {
                if (hoverUnsubscribe == null) {
                    hoverUnsubscribe = hoverState.listen { update() }
                }
            } else {
                hoverUnsubscribe?.invoke()
                update()
            }
        }
    var value = baseValue
    set(newValue) {
        val oldValue = field
        field = newValue
        if (field != oldValue) {
            onModified?.invoke()
            notifyListeners()
        }
    }

    var listenerId = 0
    val listeners = HashMap<Int, (T) -> Unit>()

    private fun notifyListeners() {
        listeners.values.forEach { it.invoke(value) }
    }

    override fun listen(onModify: (T) -> Unit): () -> Unit {
        val id = listenerId++
        listeners[id] = onModify
        onModify(value)
        return { listeners.remove(id) }
    }

    override fun getValue(): T {
        return value
    }

    fun setBaseValue(value: T) {
        inheritedUnsubscribe?.invoke()
        baseValue = value
    }

    fun setBaseValue(inheritFrom: ReadableState<T>) {
        setBaseValue(inheritFrom.getValue())
        inheritedUnsubscribe = inheritFrom.listen { newValue -> baseValue = newValue }
    }

    var transitionFactory: TransitionFactory? = null

    fun update() {
        val newValue = if (hoverState.getValue() && hoverValue != null) {
            hoverValue!!
        } else {
            baseValue
        }
        if (value != newValue) {
            if (transitionFactory != null && newValue is Double) {
                transitionFactory!!.create(this as ParameterValue<Double>, newValue)
            } else {
                value = newValue
            }
        }
    }
}