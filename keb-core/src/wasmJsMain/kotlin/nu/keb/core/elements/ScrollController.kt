package nu.keb.core.elements

import kotlinx.browser.document
import kotlinx.browser.window
import nu.keb.core.RenderContext
import nu.keb.core.elements.sizingmethods.NodeSize
import nu.keb.core.state.ReadableState
import org.w3c.dom.HTMLDivElement
import org.w3c.dom.events.WheelEvent
import kotlin.compareTo
import kotlin.text.compareTo

class ScrollController(val isHovering: ReadableState<Boolean>, val nodeSize: NodeSize) {

    class ScrollAxis {
        var scrollOffset = 0.0
        var scrollTarget = 0
        var scrollSpeed = 0.0

        fun scroll(delta: Double, fullSize: Double, innerSize: Double) {
            scrollTarget += delta.toInt()
            val maxY = (fullSize - innerSize).toInt()
            if (scrollTarget < 0) {
                scrollTarget = 0
            } else if (scrollTarget > maxY) {
                scrollTarget = maxY
            }
            scrollSpeed = (scrollTarget - scrollOffset)*4.0
        }

        fun nextScrollOffset(dt: Double): Double {
            if (scrollTarget != scrollOffset.toInt()) {
                scrollOffset += scrollSpeed * dt
                if (scrollSpeed > 0 && scrollOffset > scrollTarget) {
                    scrollOffset = scrollTarget.toDouble()
                    scrollSpeed = 0.0
                } else if (scrollSpeed < 0 && scrollOffset < scrollTarget) {
                    scrollOffset = scrollTarget.toDouble()
                    scrollSpeed = 0.0
                }
            }
            return scrollOffset
        }
    }

    private var scrollHeight: ScrollAxis? = null
    private var prevX: Double = Double.NEGATIVE_INFINITY
    private var prevY: Double = Double.NEGATIVE_INFINITY
    private var prevWidth: Double = Double.NEGATIVE_INFINITY
    private var prevHeight: Double = Double.NEGATIVE_INFINITY

    var previousParent: HTMLDivElement? = null
    val divContainer = (document.createElement("div") as HTMLDivElement).also {
        it.style.position = "fixed"
        it.style.overflowX = "hidden"
        it.style.overflowY = "hidden"
    }

    init {
        window.addEventListener("wheel") {event ->
            event as WheelEvent
            if (isHovering.getValue()) {
                val pixelsToScroll = when (event.deltaMode) {
                    WheelEvent.DOM_DELTA_PIXEL -> event.deltaY
                    WheelEvent.DOM_DELTA_LINE -> event.deltaY * 16
                    WheelEvent.DOM_DELTA_PAGE -> event.deltaY / window.innerHeight
                    else -> event.deltaY
                }
                if (pixelsToScroll != 0.0 && nodeSize.innerScrollHeight != null) {
                    this.scrollHeight?.scroll(pixelsToScroll, nodeSize.innerScrollHeight!!, nodeSize.innerHeight)
                }
            }}

    }

    fun registerScrollHeight(active: Boolean) {
        if (!active) {
            this.scrollHeight = null
            return
        }
        if (this.scrollHeight == null) {
            this.scrollHeight = ScrollAxis()
        }
    }

    fun getScrollTop() = this.scrollHeight?.scrollOffset ?: 0.0

    fun update(renderContext: RenderContext, x: Double, y: Double): RenderContext {
        this.scrollHeight?.nextScrollOffset(renderContext.dt)
        val newContainer = attach(renderContext.htmlElementsParent)
        val nextRenderContext = renderContext.copy(htmlElementsParent = newContainer)
        if (prevX != x || prevY != y || prevWidth != nodeSize.width || prevHeight != nodeSize.height) {
            prevX = x
            prevY = y
            prevWidth = nodeSize.width
            prevHeight = nodeSize.height
            newContainer.style.left = "${x.toInt()}px"
            newContainer.style.top = "${y.toInt()}px"
            newContainer.style.width = "${nodeSize.width.toInt()}px"
            newContainer.style.height = "${nodeSize.height.toInt()}px"
        }
        return nextRenderContext
    }

    fun attach(parent: HTMLDivElement): HTMLDivElement {
        if (divContainer.parentNode == null) {
            parent.appendChild(divContainer)
            previousParent = parent
        } else if (parent != previousParent) {
            divContainer.remove()
            parent.appendChild(divContainer)
            previousParent = parent
        }
        return divContainer
    }

}