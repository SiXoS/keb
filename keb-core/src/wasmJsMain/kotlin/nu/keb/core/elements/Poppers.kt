package nu.keb.core.elements

import kotlinx.browser.window
import nu.keb.core.RenderContext
import nu.keb.core.elements.sizingmethods.BlockSizingMethod
import nu.keb.core.elements.sizingmethods.Corner
import nu.keb.core.state.or
import nu.keb.core.state.states
import kotlin.reflect.KClass

var popperId = 0

data class Popper(val kNode: KNode)

val poppersByCategory = HashMap<KClass<*>, Pair<Poppers, Int>>()

class Poppers(val owner: KNode) {

    private val poppers = LinkedHashMap<Int, Popper>()

    fun push(popper: KElement, category: KClass<*>? = null): Int {
        val root = KRootNode(owner.kontext)
        val overlayNode = KOverlayed(root)
        overlayNode.add(popper)
        root.node = overlayNode
        poppers[++popperId] = Popper(root)
        if (category != null) {
            val otherPoppers = poppersByCategory[category]
            otherPoppers?.also { (poppers, id) -> poppers.close(id) }
            poppersByCategory[category] = this to popperId
        }
        return popperId
    }

    fun pushTogglePopper(popper: KElement, closeOnClickOutside: Boolean = true, category: KClass<*>? = null) {
        var popperId: Int? = null
        var outsideListener: InvertedMouseClickController? = null

        val closePopper = {
            popperId?.let { close(it) }
            popperId = null
            outsideListener?.unmount()
            outsideListener = null
        }

        owner.onMouseButton { event ->
            if (event.type == MouseButtonType.CLICK && event.button is LeftMouseButton) {
                if (popperId != null) {
                    closePopper()
                } else {
                    popperId = push(popper, category)
                    if (closeOnClickOutside) {
                        val popperNode = poppers[popperId]!!.kNode
                        val hoveringEither = owner.hoverState() or popperNode.hoverState()
                        outsideListener = InvertedMouseClickController(hoveringEither, closePopper)
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalWasmJsInterop::class)
    fun pushHoverPopper(
        popper: KElement,
        keepOpenOnPopperHover: Boolean = true,
        gracePeriodMs: Int? = 200,
        category: KClass<*>? = null,
    ) {
        var openPopper: Int? = null
        var interval: Int? = null
        var hoveringPopper = false
        var hoveringOwner = false
        val onStoppedHovering = {
            if (openPopper != null && !hoveringPopper && !hoveringOwner) {
                if (gracePeriodMs != null && gracePeriodMs > 0) {
                    if (interval != null) {
                        window.clearInterval(interval!!)
                    }
                    interval = window.setInterval({
                        openPopper?.also { close(it) }
                        openPopper = null
                        null
                    }, gracePeriodMs)
                } else {
                    close(openPopper!!)
                    openPopper = null
                }
            }
        }
        owner.hoverState().listen { hovering ->
            hoveringOwner = hovering
            if (hovering) {
                if (interval != null) {
                    window.clearInterval(interval!!)
                }
                if (openPopper == null) {
                    openPopper = push(popper, category)
                    if (keepOpenOnPopperHover) {
                        val popperNode = poppers[openPopper]!!.kNode
                        popperNode.hoverState().listen { hoveringOnPopper ->
                            hoveringPopper = hoveringOnPopper
                            if (hoveringOnPopper) {
                                interval?.also { window.clearInterval(it) }
                            } else {
                                onStoppedHovering()
                            }
                        }
                    }
                }
            } else {
                onStoppedHovering()
            }
        }
    }

    fun close(handle: Int) {
        poppers.remove(handle)
    }

    fun render(renderContext: RenderContext, ownerX: Double, ownerY: Double) {
        poppers.values.forEach {
            it.kNode.beforeRecalculate()
            val sizing = it.kNode.sizing(BlockSizingMethod::class)
            sizing.calculateWidth(WrapDimensions(null), renderContext.canvasContext)
            sizing.calculateHeight(WrapDimensions(null), renderContext.canvasContext)
            val (offsetX, offsetY) = sizing.getCorner(Corner.BOTTOM_LEFT)
            val x = ownerX + offsetX
            val y = ownerY + offsetY
            it.kNode.render(renderContext, x, y, RenderPhase.CONTENT)
            it.kNode.render(renderContext, x, y, RenderPhase.POPPERS)
        }
    }

    fun handleHover(ownerX: Double, ownerY: Double, hoveringNodes: MutableList<KNode>): Boolean {
        val poppersInReverse = poppers.values.reversed()
        if (poppersInReverse.any {
                val sizing = it.kNode.sizing(BlockSizingMethod::class)
                val (offsetX, offsetY) = sizing.getCorner(Corner.BOTTOM_LEFT)
                val x = ownerX + offsetX
                val y = ownerY + offsetY
                it.kNode.handleHoverPoppers(x, y, hoveringNodes)
            }) {
            return true
        }
        return poppersInReverse.any {
            val sizing = it.kNode.sizing(BlockSizingMethod::class)
            val (offsetX, offsetY) = sizing.getCorner(Corner.BOTTOM_LEFT)
            val x = ownerX + offsetX
            val y = ownerY + offsetY
            it.kNode.handleHover(x, y, hoveringNodes)
        }
    }

    fun clear() {
        poppers.clear()
    }

    fun isNotEmpty() = poppers.isNotEmpty()

}