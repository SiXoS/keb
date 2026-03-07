package nu.keb.core.elements.decorations

import nu.keb.core.elements.layout.BorderRadius
import nu.keb.core.elements.parameters.ParameterValue
import nu.keb.core.roundedRect
import nu.keb.core.state.ReadableState
import org.w3c.dom.CanvasFillRule
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.EVENODD

data class InsetShadow(val blurAmount: ParameterValue<Double>, val shadowColor: ParameterValue<String>) {

    companion object {
        fun default(hoverState: ReadableState<Boolean>) = InsetShadow(
            ParameterValue(0.0, hoverState),
            ParameterValue("#ccc", hoverState),
        )
    }

    @OptIn(ExperimentalWasmJsInterop::class)
    fun render(
        x: Double,
        y: Double,
        width: Double,
        height: Double,
        borderRadius: BorderRadius,
        twoDContext: CanvasRenderingContext2D,
    ) {
        if (blurAmount.value == 0.0) {
            return
        }
        twoDContext.save()

        twoDContext.shadowBlur = blurAmount.value
        twoDContext.shadowColor = shadowColor.value
        twoDContext.fillStyle = twoDContext.shadowColor.toJsString()

        twoDContext.beginPath()
        roundedRect(
            x,
            y,
            width,
            height,
            borderRadius.topLeft.value,
            borderRadius.topRight.value,
            borderRadius.bottomRight.value,
            borderRadius.bottomLeft.value,
            twoDContext
        )
        twoDContext.clip()

        twoDContext.beginPath()
        twoDContext.rect(x - 10, y - 10, width + 20, height + 20)
        roundedRect(
            x,
            y,
            width,
            height,
            borderRadius.topLeft.value,
            borderRadius.topRight.value,
            borderRadius.bottomRight.value,
            borderRadius.bottomLeft.value,
            twoDContext
        )
        twoDContext.fill(CanvasFillRule.EVENODD)

        twoDContext.restore()
    }

}

