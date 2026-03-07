package nu.keb.core.elements.decorations

import nu.keb.core.elements.layout.BorderRadius
import nu.keb.core.elements.parameters.ParameterValue
import nu.keb.core.roundedRect
import nu.keb.core.state.ReadableState
import org.w3c.dom.CanvasFillRule
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.EVENODD

data class DropShadow(val blurAmount: ParameterValue<Double>, val shadowColor: ParameterValue<String>) {

    companion object {
        fun default(hoverState: ReadableState<Boolean>) = DropShadow(
            ParameterValue(0.0, hoverState),
            ParameterValue("#ccc", hoverState),
        )
    }

    fun isEmpty() = blurAmount.value == 0.0

}

