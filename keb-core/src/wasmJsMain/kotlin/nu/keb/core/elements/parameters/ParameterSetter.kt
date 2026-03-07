package nu.keb.core.elements

import nu.keb.core.elements.decorations.CursorType
import nu.keb.core.elements.parameters.FontStyle

interface ParameterSetter {


    fun font(
        family: String? = null,
        size: Double? = null,
        style: FontStyle? = null,
        color: String? = null,
        weight: Double? = null,
    )

    fun background(backgroundColor: String)
    fun border(
        size: Double? = null,
        color: String? = null,
    )
    fun border(
        top: Double? = null,
        right: Double? = null,
        bottom: Double? = null,
        left: Double? = null,
        color: String? = null,
    )

    fun pad(padding: Double)
    fun pad(verticalPadding: Double? = null, horizontalPadding: Double? = null)
    fun pad(top: Double? = null, right: Double? = null, bottom: Double? = null, left: Double? = null)
    fun insetShadow(blurAmount: Double? = null, color: String? = null)
    fun dropShadow(blurAmount: Double? = null, color: String? = null)
    fun borderRadius(radius: Double)
    fun borderRadius(
        topLeft: Double? = null,
        topRight: Double? = null,
        bottomRight: Double? = null,
        bottomLeft: Double? = null,
    )

    fun cursor(cursor: CursorType)

    fun whenHovering(parameters: ParameterSetter.() -> Unit)

}