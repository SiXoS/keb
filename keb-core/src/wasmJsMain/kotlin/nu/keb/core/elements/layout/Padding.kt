package nu.keb.core.elements.layout

import nu.keb.core.elements.decorations.DropShadow
import nu.keb.core.elements.parameters.ParameterValue
import nu.keb.core.state.ReadableState

data class Padding(
    var top: ParameterValue<Double>,
    val right: ParameterValue<Double>,
    val bottom: ParameterValue<Double>,
    val left: ParameterValue<Double>,
) {

    companion object {
        fun default(hoverState: ReadableState<Boolean>, onModified: () -> Unit) = Padding(
            ParameterValue(0.0, hoverState, onModified),
            ParameterValue(0.0, hoverState, onModified),
            ParameterValue(0.0, hoverState, onModified),
            ParameterValue(0.0, hoverState, onModified),
        )
    }

}