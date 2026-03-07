package nu.keb.core.elements

import kotlinx.browser.document
import nu.keb.core.state.ReadableState
import org.w3c.dom.events.Event

class InvertedMouseClickController(val hovering: ReadableState<Boolean>, val callback: () -> Unit) {

    val eventListener: ((Event) -> Unit)? = { event: Event ->
        if (!hovering.getValue()) {
            callback()
        }
    }

    init {
        document.addEventListener("click", eventListener)
    }

    fun unmount() {
        document.removeEventListener("click", eventListener)
    }

}