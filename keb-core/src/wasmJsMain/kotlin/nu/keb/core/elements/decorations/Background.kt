package nu.keb.core.elements.decorations

import nu.keb.core.elements.layout.BorderRadius
import nu.keb.core.elements.parameters.ParameterValue
import nu.keb.core.roundedRect
import nu.keb.core.state.ReadableState
import org.w3c.dom.CanvasRenderingContext2D

data class Background(var color: ParameterValue<String>) {

    companion object {
        fun default(hoverState: ReadableState<Boolean>) =
            Background(ParameterValue("NONE", hoverState))
    }

    fun isEmpty() = color.value == "NONE"

    @OptIn(ExperimentalWasmJsInterop::class)
    fun render(
        x: Double,
        y: Double,
        width: Double,
        height: Double,
        borderRadius: BorderRadius?,
        dropShadow: DropShadow?,
        twoDContext: CanvasRenderingContext2D,
    ) {
        if ((dropShadow == null || dropShadow.isEmpty()) && color.value == "NONE"){
            return
        }
        twoDContext.save()
        if (dropShadow?.isEmpty() == false) {
            twoDContext.shadowBlur = dropShadow.blurAmount.value
            twoDContext.shadowColor = dropShadow.shadowColor.value
        }
        twoDContext.fillStyle = color.value.toJsString()
        twoDContext.beginPath()
        roundedRect(
            x,
            y,
            width,
            height,
            borderRadius?.topLeft?.value ?: 0.0,
            borderRadius?.topRight?.value ?: 0.0,
            borderRadius?.bottomRight?.value ?: 0.0,
            borderRadius?.bottomLeft?.value ?: 0.0,
            twoDContext,
        )
        twoDContext.fill()
        twoDContext.restore()
    }

}