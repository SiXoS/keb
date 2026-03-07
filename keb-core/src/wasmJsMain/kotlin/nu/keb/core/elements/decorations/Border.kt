package nu.keb.core.elements.decorations

import nu.keb.core.elements.layout.BorderRadius
import nu.keb.core.elements.parameters.ParameterValue
import nu.keb.core.state.ReadableState
import org.w3c.dom.CanvasRenderingContext2D
import kotlin.math.max

data class Border(
    val topSize: ParameterValue<Double>,
    val rightSize: ParameterValue<Double>,
    val bottomSize: ParameterValue<Double>,
    val leftSize: ParameterValue<Double>,
    val color: ParameterValue<String>,
) {

    companion object {
        fun default(hoverState: ReadableState<Boolean>) = Border(
            ParameterValue(0.0, hoverState),
            ParameterValue(0.0, hoverState),
            ParameterValue(0.0, hoverState),
            ParameterValue(0.0, hoverState),
            ParameterValue("#000", hoverState),
        )
    }

    fun isEmpty(): Boolean =
        topSize.value == 0.0 && rightSize.value == 0.0 && bottomSize.value == 0.0 && leftSize.value == 0.0

    @OptIn(ExperimentalWasmJsInterop::class)
    fun render(
        x: Double,
        y: Double,
        width: Double,
        height: Double,
        radius: BorderRadius,
        twoDContext: CanvasRenderingContext2D,
    ) {
        if (isEmpty()) {
            return
        }
        twoDContext.fillStyle = color.value.toJsString()
        if (radius.isEmpty()) {
            twoDContext.fillRect(x, y, width, topSize.value)
            twoDContext.fillRect(x + width - rightSize.value, y, rightSize.value, height)
            twoDContext.fillRect(x, y + height - bottomSize.value, width, bottomSize.value)
            twoDContext.fillRect(x, y, leftSize.value, height)
        } else {
            val outerEndX = x + width
            val outerEndY = y + height
            val innerX = x + leftSize.value
            val innerY = y + topSize.value
            val innerEndX = x + width - rightSize.value
            val innerEndY = y + height - bottomSize.value
            val radiusTopRight = radius.topRight.value
            val radiusBottomRight = radius.bottomRight.value
            val radiusTopLeft = radius.topLeft.value
            val radiusBottomLeft = radius.bottomLeft.value

            val innerTopRightRadius = radiusTopRight - max(topSize.value, rightSize.value)
            twoDContext.beginPath()
            twoDContext.moveTo(x + radiusTopLeft, y)
            twoDContext.lineTo(outerEndX - radiusTopRight, y)
            twoDContext.arcTo(outerEndX, y, outerEndX, y + radiusTopRight, radiusTopRight)
            twoDContext.lineTo(innerEndX, y + radiusTopRight)
            twoDContext.arcTo(innerEndX, innerY, innerEndX - innerTopRightRadius, innerY, innerTopRightRadius)
            twoDContext.lineTo(x + radiusTopLeft, innerY)
            twoDContext.closePath()
            twoDContext.fill()

            val innerBottomRightRadius = radiusBottomRight - max(bottomSize.value, rightSize.value)
            twoDContext.beginPath()
            twoDContext.moveTo(outerEndX, y + radiusTopRight)
            twoDContext.lineTo(outerEndX, outerEndY - radiusBottomRight)
            twoDContext.arcTo(outerEndX, outerEndY, outerEndX - radiusBottomRight, outerEndY, radiusBottomRight)
            twoDContext.lineTo(outerEndX - radiusBottomRight, innerEndY)
            twoDContext.arcTo(
                innerEndX,
                innerEndY,
                innerEndX,
                innerEndY - innerBottomRightRadius,
                innerBottomRightRadius
            )
            twoDContext.lineTo(innerEndX, y + radiusTopRight)
            twoDContext.closePath()
            twoDContext.fill()

            val innerBottomLeftRadius = radiusBottomLeft - max(bottomSize.value, leftSize.value)
            twoDContext.beginPath()
            twoDContext.moveTo(outerEndX - radiusBottomRight, outerEndY)
            twoDContext.lineTo(x + radiusBottomLeft, outerEndY)
            twoDContext.arcTo(x, outerEndY, x, outerEndY - radiusBottomLeft, radiusBottomLeft)
            twoDContext.lineTo(innerX, outerEndY - radiusBottomLeft)
            twoDContext.arcTo(innerX, innerEndY, innerX + innerBottomLeftRadius, innerEndY, innerBottomLeftRadius)
            twoDContext.lineTo(outerEndX - radiusBottomRight, innerEndY)
            twoDContext.closePath()
            twoDContext.fill()

            val innerTopLeftRadius = radiusTopLeft - max(topSize.value, leftSize.value)
            twoDContext.beginPath()
            twoDContext.moveTo(x, outerEndY - radiusBottomLeft)
            twoDContext.lineTo(x, y + radiusTopLeft)
            twoDContext.arcTo(x, y, x + radiusTopLeft, y, radiusTopLeft)
            twoDContext.lineTo(x + radiusTopLeft, innerY)
            twoDContext.arcTo(innerX, innerY, innerX, innerY + innerTopLeftRadius, innerTopLeftRadius)
            twoDContext.lineTo(innerX, outerEndY - radiusBottomLeft)
            twoDContext.closePath()
            twoDContext.fill()
        }
    }
}