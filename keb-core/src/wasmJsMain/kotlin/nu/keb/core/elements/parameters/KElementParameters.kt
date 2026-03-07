package nu.keb.core.elements

import nu.keb.core.elements.decorations.Background
import nu.keb.core.elements.decorations.Border
import nu.keb.core.elements.decorations.CursorType
import nu.keb.core.elements.decorations.DropShadow
import nu.keb.core.elements.decorations.InsetShadow
import nu.keb.core.elements.layout.BorderRadius
import nu.keb.core.elements.layout.Padding
import nu.keb.core.elements.parameters.Font
import nu.keb.core.elements.parameters.FontStyle
import nu.keb.core.elements.parameters.ParameterValue
import nu.keb.core.elements.parameters.TransitionParameter
import nu.keb.core.state.ReadableState


interface ParameterUpdater {
    fun <T> update(parameter: ParameterValue<T>, newValue: T?)
}

class BaseParameterUpdater: ParameterUpdater {
    override fun <T> update(parameter: ParameterValue<T>, newValue: T?) {
        if (newValue != null) {
            parameter.setBaseValue(newValue)
        }
    }
}

class HoverParameterUpdater: ParameterUpdater {
    override fun <T> update(parameter: ParameterValue<T>, newValue: T?) {
        if (newValue != null) {
            parameter.hoverValue = newValue
        }
    }
}

class KElementParameters(
    private val parentParameters: KElementParameters?,
    private val updater: ParameterUpdater = BaseParameterUpdater()
) : ParameterSetter {
    internal lateinit var background: Background
    internal lateinit var border: Border
    internal lateinit var shadow: InsetShadow
    internal lateinit var dropShadow: DropShadow
    internal lateinit var padding: Padding
    internal lateinit var borderRadius: BorderRadius
    internal lateinit var cursor: ParameterValue<CursorType>
    internal lateinit var font: Font

    fun initiate(hoverState: ReadableState<Boolean>, markDirty: () -> Unit) {
        background = Background.default(hoverState)
        borderRadius = BorderRadius.default(hoverState)
        border = Border.default(hoverState)
        shadow = InsetShadow.default(hoverState)
        dropShadow = DropShadow.default(hoverState)
        padding = Padding.default(hoverState, markDirty)
        cursor = ParameterValue(CursorType.DEFAULT, hoverState)
        font = Font.default(hoverState, markDirty, parentParameters)
    }

    fun copy(parentParameters: KElementParameters?, updater: ParameterUpdater): KElementParameters {
        val parameters = KElementParameters(parentParameters, updater)
        parameters.background = background
        parameters.borderRadius = borderRadius
        parameters.border = border
        parameters.shadow = shadow
        parameters.dropShadow = dropShadow
        parameters.padding = padding
        parameters.cursor = cursor
        parameters.font = font
        return parameters
    }

    override fun whenHovering(parameters: ParameterSetter.() -> Unit) {
        parameters.invoke(this.copy(null, HoverParameterUpdater()))
    }

    fun toParameterValues(transitionParameter: TransitionParameter): List<ParameterValue<Double>> {
        return when (transitionParameter) {
            TransitionParameter.BORDER_TOP -> listOf(border.topSize)
            TransitionParameter.BORDER_RIGHT -> listOf(border.rightSize)
            TransitionParameter.BORDER_BOTTOM -> listOf(border.bottomSize)
            TransitionParameter.BORDER_LEFT -> listOf(border.leftSize)
            TransitionParameter.PADDING_TOP -> listOf(padding.top)
            TransitionParameter.PADDING_RIGHT -> listOf(padding.right)
            TransitionParameter.PADDING_BOTTOM -> listOf(padding.bottom)
            TransitionParameter.PADDING_LEFT -> listOf(padding.left)
            TransitionParameter.PADDING -> listOf(padding.top, padding.right, padding.bottom, padding.left)
            TransitionParameter.FONT_SIZE -> {
                font.size.setBaseValue(font.size.baseValue)
                listOf(font.size)
            }
            TransitionParameter.FONT_WEIGHT -> {
                font.weight.setBaseValue(font.weight.baseValue)
                listOf(font.weight)
            }
        }
    }

    override fun font(
        family: String?,
        size: Double?,
        style: FontStyle?,
        color: String?,
        weight: Double?,
    ) {
        updater.update(font.family, family)
        updater.update(font.size, size)
        updater.update(font.style, style)
        updater.update(font.color, color)
        updater.update(font.weight, weight)
    }

    override fun border(size: Double?, color: String?) {
        border(size, size, size, size, color)
    }

    override fun background(backgroundColor: String) {
        updater.update(background.color, backgroundColor)
    }

    override fun border(top: Double?, right: Double?, bottom: Double?, left: Double?, color: String?) {
        updater.update(border.topSize, top)
        updater.update(border.rightSize, right)
        updater.update(border.bottomSize, bottom)
        updater.update(border.leftSize, left)
        updater.update(border.color, color)
    }

    override fun pad(padding: Double) {
        pad(padding, padding, padding, padding)
    }

    override fun pad(verticalPadding: Double?, horizontalPadding: Double?) {
        pad(verticalPadding, horizontalPadding, verticalPadding, horizontalPadding)
    }

    override fun pad(top: Double?, right: Double?, bottom: Double?, left: Double?) {
        updater.update(padding.top, top)
        updater.update(padding.right, right)
        updater.update(padding.bottom, bottom)
        updater.update(padding.left, left)
    }

    override fun insetShadow(blurAmount: Double?, color: String?) {
        updater.update(shadow.blurAmount, blurAmount)
        updater.update(shadow.shadowColor, color)
    }

    override fun dropShadow(blurAmount: Double?, color: String?) {
        updater.update(dropShadow.blurAmount, blurAmount)
        updater.update(dropShadow.shadowColor, color)
    }

    override fun borderRadius(radius: Double) {
        borderRadius(radius, radius, radius, radius)
    }

    override fun borderRadius(topLeft: Double?, topRight: Double?, bottomRight: Double?, bottomLeft: Double?) {
        updater.update(borderRadius.topLeft, topLeft)
        updater.update(borderRadius.topRight, topRight)
        updater.update(borderRadius.bottomRight, bottomRight)
        updater.update(borderRadius.bottomLeft, bottomLeft)
    }

    override fun cursor(cursor: CursorType) {
        updater.update(this.cursor, cursor)
    }

}