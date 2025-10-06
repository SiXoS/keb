package nu.keb.core.elements.computational

import nu.keb.core.elements.Dimensions
import nu.keb.core.elements.KElement
import nu.keb.core.elements.Size
import nu.keb.core.state.NullableState
import nu.keb.core.state.ObjectState
import nu.keb.core.state.PrimitiveState
import nu.keb.core.utils.Cloneable
import org.w3c.dom.CanvasRenderingContext2D

class KNullable<T: Cloneable<T>, O: ObjectState<T, O>, NS: NullableState<T, O, NS, P>, P : PrimitiveState<O?, NS>>(
    val nullableState: NullableState<T, O, NS, P>,
    val setCase: (objectState: O) -> KElement
): KElement() {

    var nullCase: (() -> KElement)? = null
    var activeElement: KElement? = null
    var wasNull: Boolean? = null

    init {
        nullableState.listen {
            updateActiveElement()
            dirty = true
        }
    }

    private fun updateActiveElement() {
        val isNull = nullableState.value == null
        if (wasNull != isNull) {
            wasNull = isNull
            activeElement = if (isNull) {
                nullCase?.invoke()
            } else {
                setCase.invoke(nullableState.value!!)
            }
            activeElement?.parent = this
        }
    }

    fun els(nullCase: () -> KElement): KNullable<T, O, NS, P> {
        this.nullCase = nullCase
        return this
    }

    override fun doCalculateWidth(
        dimensions: Dimensions,
        twoDContext: CanvasRenderingContext2D,
    ): Size {
        updateActiveElement()
        return if (activeElement != null){
            activeElement?.calculateWidth(dimensions, twoDContext) ?: Size(0.0)
        } else {
            Size(0.0)
        }
    }

    override fun doCalculateHeight(
        dimensions: Dimensions,
        twoDContext: CanvasRenderingContext2D,
    ): Size {
        updateActiveElement()
        return if (activeElement != null){
            activeElement?.calculateHeight(dimensions, twoDContext) ?: Size(0.0)
        } else {
            Size(0.0)
        }
    }

    override fun doRender(
        twoDContext: CanvasRenderingContext2D,
        x: Double,
        y: Double,
    ): Size {
        return activeElement?.render(twoDContext, x, y) ?: Size(0.0)
    }

    override fun doAfterCalculateSize() {
        activeElement?.afterCalculateSize()
    }
}