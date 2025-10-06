package nu.keb.core.elements.computational

import nu.keb.core.elements.Dimensions
import nu.keb.core.elements.KElement
import nu.keb.core.elements.Size
import nu.keb.core.state.PrimitiveState
import nu.keb.core.state.ReadableState
import org.w3c.dom.CanvasRenderingContext2D

class KIf(val condition: ReadableState<Boolean>, val trueCase: () -> KElement): KElement() {

    var falseCase: (() -> KElement?)? = null
    var activeElement: KElement? = null
    var prevConditionValue: Boolean? = null
    var elseKIf: KIf? = null

    init {
        condition.listen {
            updateActiveElement()
            dirty = true
        }
    }

    private fun updateActiveElement() {
        if (prevConditionValue != condition.getValue()) {
            prevConditionValue = condition.getValue()
            if (condition.getValue()) {
                activeElement = trueCase()
            } else {
                falseCase?.also { activeElement = it() }
            }
            activeElement?.parent = this
        }
    }

    fun els(falseCase: () -> KElement): KIf {
        this.falseCase = falseCase
        return this
    }

    fun elseIf(condition: ReadableState<Boolean>, trueCase: () -> KElement): KIf {
        if (elseKIf != null) {
            elseKIf?.elseIf(condition, trueCase)
        } else {
            elseKIf = KIf(condition, trueCase)
        }
        this.falseCase = { elseKIf }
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