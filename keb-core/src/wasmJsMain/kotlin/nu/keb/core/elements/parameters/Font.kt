package nu.keb.core.elements.parameters

import nu.keb.core.elements.KElementParameters
import nu.keb.core.elements.KNode
import nu.keb.core.elements.parameters.ParameterValue
import nu.keb.core.kontexts.MergableKontextual
import nu.keb.core.state.ReadableState
import nu.keb.core.state.SOString
import nu.keb.core.state.states

enum class FontStyle {
    NORMAL,
    ITALIC;

    fun toCssString() = name.lowercase()
}

data class Font(
    var family: ParameterValue<String>,
    val size: ParameterValue<Double>,
    val style: ParameterValue<FontStyle>,
    val color: ParameterValue<String>,
    val weight: ParameterValue<Double>,
) {
    private lateinit var cssFontString: String

    init {
        states(family, size, style, weight) { f, sz, st, w ->
            cssFontString = "${st.toCssString()} $w ${sz}px $f"
        }
    }

    companion object {
        fun default(hoverState: ReadableState<Boolean>, onModified: () -> Unit, parentParameters: KElementParameters?) =
            Font(
                defaultValue(parentParameters?.font?.family, "sans-serif", hoverState, onModified),
                defaultValue(parentParameters?.font?.size, 16.0, hoverState, onModified),
                defaultValue(parentParameters?.font?.style, FontStyle.NORMAL, hoverState, onModified),
                defaultValue(parentParameters?.font?.color, "#000", hoverState, onModified),
                defaultValue(parentParameters?.font?.weight, 400.0, hoverState, onModified),
            )

        fun <T> defaultValue(parent: ReadableState<T>?, default: T, hoverState: ReadableState<Boolean>, onModified: () -> Unit): ParameterValue<T> {
            return if (parent != null) {
                ParameterValue(parent, hoverState, onModified)
            } else {
                ParameterValue(default, hoverState, onModified)
            }
        }
    }

    fun toFontCssString(): String {
        return cssFontString
    }

    fun toCssColorString() = color.value

}
