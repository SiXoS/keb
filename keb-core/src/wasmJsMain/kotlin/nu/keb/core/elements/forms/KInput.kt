package nu.keb.core.elements.forms

import kotlinx.browser.document
import kotlinx.dom.appendElement
import nu.keb.core.RenderContext
import nu.keb.core.elements.AbstractSquareKNode
import nu.keb.core.elements.Dimensions
import nu.keb.core.elements.FillDimensions
import nu.keb.core.elements.FunctionKElement
import nu.keb.core.elements.KElement
import nu.keb.core.elements.KNode
import nu.keb.core.elements.KNodeWithChildren
import nu.keb.core.elements.LeftMouseButton
import nu.keb.core.elements.MinDimensions
import nu.keb.core.elements.MouseButtonType
import nu.keb.core.elements.RenderPhase
import nu.keb.core.elements.WrapDimensions
import nu.keb.core.elements.decorations.CursorType
import nu.keb.core.state.SString
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.HTMLInputElement

fun <T> KNodeWithChildren<T>.kInput(text: SString, modifiers: T? = null, init: (KInput.() -> Unit)? = null) {
    add(FunctionKElement { KInput(text, it).apply { init?.invoke(this) } }, modifiers)
}

class KInput(val text: SString, parent: KNode) : AbstractSquareKNode(parent) {

    var inputElement: HTMLInputElement? = null
    var prevWidth = 0.0
    var prevHeight = 0.0
    var prevX = 0.0
    var prevY = 0.0
    var focusListenerUnsubscribe: () -> Unit

    init {
        focusListenerUnsubscribe = onMouseButton { event ->
            if (event.type == MouseButtonType.DOWN && event.button is LeftMouseButton) {
                inputElement?.focus()
            }
        }
    }

    override fun doCalculateWidth(
        dimensions: Dimensions,
        twoDContext: CanvasRenderingContext2D,
    ): Double {
        return when (dimensions) {
            is FillDimensions -> dimensions.size
            is WrapDimensions -> dimensions.squeezeSize ?: 100.0
            is MinDimensions -> 10.0
        }
    }

    override fun doCalculateHeight(
        dimensions: Dimensions,
        twoDContext: CanvasRenderingContext2D,
    ): Double {
        return when (dimensions) {
            is FillDimensions -> dimensions.size
            is WrapDimensions -> 20.0
            is MinDimensions -> 20.0
        }
    }

    override fun doRender(
        renderContext: RenderContext,
        x: Double,
        y: Double,
        renderPhase: RenderPhase,
    ) {
        if (renderPhase != RenderPhase.CONTENT) {
            return
        }
        if (inputElement == null) {
            renderContext.htmlElementsParent.appendElement("input") {
                this as HTMLInputElement
                this.style.width = "${nodeSize().innerWidth.toInt()}px"
                this.style.height = "${nodeSize().innerHeight.toInt()}px"
                this.style.top = "${y.toInt()}px"
                this.style.left = "${x.toInt()}px"

                this.value = text.value
                this.oninput = { event -> text.value = this.value }
                text.listen { this.value = it }
                inputElement = this
            }
            prevX = x
            prevY = y
            prevWidth = nodeSize().innerWidth
            prevHeight = nodeSize().innerHeight
        } else {
            if (x != prevX || y != prevY || nodeSize().innerWidth != prevWidth || nodeSize().innerHeight != prevHeight) {
                inputElement!!.style.left = "${x.toInt()}px"
                inputElement!!.style.top = "${y.toInt()}px"
                inputElement!!.style.width = "${nodeSize().innerWidth.toInt()}px"
                inputElement!!.style.height = "${nodeSize().innerHeight.toInt()}px"
                prevX = x
                prevY = y
                prevWidth = nodeSize().innerWidth
                prevHeight = nodeSize().innerHeight
            }
        }
    }

    fun linkInputFrame(container: KNode) {
        container.cursor(CursorType.TEXT)
        focusListenerUnsubscribe()
        focusListenerUnsubscribe = container.onMouseButton { event ->
            if (event.type == MouseButtonType.DOWN && event.button is LeftMouseButton) {
                if (document.activeElement != inputElement && event.browserEvent.target != inputElement) {
                    inputElement?.focus()
                }
            }
        }
    }

    override fun handleHoverChildren(x: Double, y: Double, hoveringNodes: MutableList<KNode>): Boolean {
        return false
    }

    override fun handleHoverChildrenPoppers(x: Double, y: Double, hoveringNodes: MutableList<KNode>): Boolean {
        return false
    }
}