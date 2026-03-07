package nu.keb.core.elements.layout

import nu.keb.core.elements.parameters.ParameterValue
import nu.keb.core.state.ReadableState

data class BorderRadius(
    val topLeft: ParameterValue<Double>,
    val topRight: ParameterValue<Double>,
    val bottomRight: ParameterValue<Double>,
    val bottomLeft: ParameterValue<Double>,
) {

    fun isEmpty() = topLeft.value == 0.0 && topRight.value == 0.0 && bottomLeft.value == 0.0 && bottomRight.value == 0.0

    companion object {
        fun default(hoverState: ReadableState<Boolean>) = BorderRadius(
            ParameterValue(0.0, hoverState),
            ParameterValue(0.0, hoverState),
            ParameterValue(0.0, hoverState),
            ParameterValue(0.0, hoverState),
        )
    }

}