package nu.keb.core.elements

import kotlinx.browser.document
import nu.keb.core.state.SBoolean
import org.w3c.dom.events.MouseEvent

sealed class MouseButton(val id: Short) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is MouseButton) return false

        if (id != other.id) return false

        return true
    }

    override fun hashCode(): Int {
        return id.toInt()
    }
}

class LeftMouseButton() : MouseButton(0)
class MiddleMouseButton() : MouseButton(1)
class RightMouseButton() : MouseButton(2)
class NumberedButton(id: Short) : MouseButton(id)

enum class MouseButtonType {
    DOWN,
    UP,
    CLICK,
}

open class Event(val browserEvent: org.w3c.dom.events.Event) {
    fun preventBrowserDefault() {
        browserEvent.preventDefault()
    }
}

class MouseButtonEvent(
    val button: MouseButton,
    val type: MouseButtonType,
    browserEvent: org.w3c.dom.events.Event,
) : Event(browserEvent)

typealias MouseButtonHandler = (event: MouseButtonEvent) -> Unit

class MouseController(val isHovering: SBoolean) {

    var handlerId = 0
    val handlers = HashMap<Int, MouseButtonHandler>()

    init {
        document.body!!.addEventListener("mousedown"){ event ->
            event.preventDefault()
            event as MouseEvent
            if (isHovering.value) {
                val button = when (event.button.toInt()) {
                    0 -> LeftMouseButton()
                    1 -> MiddleMouseButton()
                    2 -> RightMouseButton()
                    else -> NumberedButton(event.button)
                }
                handlers.forEach { (key, handler) -> handler.invoke(MouseButtonEvent(button, MouseButtonType.DOWN, event)) }
            }
        }
        document.body!!.addEventListener("mouseup") { event ->
            event.preventDefault()
            event as MouseEvent
            val button = when (event.button.toInt()) {
                0 -> LeftMouseButton()
                1 -> MiddleMouseButton()
                2 -> RightMouseButton()
                else -> NumberedButton(event.button)
            }
            handlers.forEach { (key, handler) -> handler.invoke(MouseButtonEvent(button, MouseButtonType.UP, event)) }
        }
        document.body!!.addEventListener("click") { event ->
            event.preventDefault()
            event as MouseEvent
            if (isHovering.value) {
                val button = when (event.button.toInt()) {
                    0 -> LeftMouseButton()
                    1 -> MiddleMouseButton()
                    2 -> RightMouseButton()
                    else -> NumberedButton(event.button)
                }
                handlers.forEach { (key, handler) -> handler.invoke(MouseButtonEvent(button, MouseButtonType.CLICK, event)) }
            }
        }
    }

    fun onMouseButton(handler: MouseButtonHandler): () -> Unit {
        val id = handlerId++
        handlers[id] = handler
        return { handlers.remove(id) }
    }

}