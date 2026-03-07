package nu.keb.core

import kotlinx.browser.document
import kotlinx.browser.window
import nu.keb.core.elements.KNode
import nu.keb.core.elements.KNodeWithChildren
import nu.keb.core.elements.KOverlayed
import nu.keb.core.elements.KRootNode
import nu.keb.core.elements.RenderPhase
import nu.keb.core.elements.decorations.CursorType
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLDivElement
import org.w3c.dom.HTMLElement
import org.w3c.dom.PopStateEvent
import kotlin.math.max
import kotlin.time.TimeSource

val start = TimeSource.Monotonic.markNow()
@OptIn(ExperimentalWasmJsInterop::class)
fun startKeb(definition: KNodeWithChildren<Unit>.() -> Unit) {
    val canvasElement = document.getElementById("gl-canvas") as HTMLCanvasElement
    var width = window.innerWidth
    var height = window.innerHeight
    canvasElement.width = width
    canvasElement.height = height
    val gl = canvasElement.getContext("2d") as CanvasRenderingContext2D
    val htmlElement = document.getElementById("html-elements") as HTMLDivElement

    val kontext = Kontext(gl, window.location.pathname)
    window.addEventListener("popstate") { event ->
        event is PopStateEvent
        kontext.pageState.path.value = window.location.pathname
    }

    val rootNode = KRootNode(kontext)
    val rootOverlayNode = KOverlayed(rootNode)
    rootNode.node = rootOverlayNode
    definition.invoke(rootOverlayNode)

    rootNode.calculateSize(gl, width, height)
    document.body?.onresize = {
        width = window.innerWidth
        height = window.innerHeight
        if (width > canvasElement.width) {
            canvasElement.width = max(width, canvasElement.width*2)
        }
        if (height > canvasElement.height) {
            canvasElement.height = max(height, canvasElement.height*2)
        }
        rootNode.calculateSize(gl, width, height)
    }

    val inputCaptureElement = document.getElementById("input-capture") as HTMLElement
    inputCaptureElement.onmousemove = { event ->
        kontext.pageState.mouseX = event.clientX
        kontext.pageState.mouseY = event.clientY
    }
    inputCaptureElement.onmouseout = { event ->
        if (event.relatedTarget == null) {
            kontext.pageState.mouseX = null
            kontext.pageState.mouseY = null
        }
    }

    val renderer = KebRenderer(rootNode, kontext, htmlElement)
    window.requestAnimationFrame { renderer.render(it) }
}

class KebRenderer(val rootNode: KRootNode, val kontext: Kontext, val htmlElement: HTMLDivElement) {
    var time = TimeSource.Monotonic.markNow()
    var prevTime = 0.0
    var dt = 0.0
    var frames = 0
    var currentCursor = CursorType.DEFAULT
    val previouslyHoveringNodes = mutableListOf<KNode>()
    val newHoveringNodes = mutableListOf<KNode>()
    val newHoveringIds = mutableSetOf<Int>()
    val dirtyNodes = mutableListOf<KNode>()
    fun render(timestamp: Double) {
        frames++
        try {
            if (prevTime == 0.0) {
                prevTime = timestamp
            }
            dt = (timestamp - prevTime)/1000.0
            prevTime = timestamp
            if (frames % 120 == 0) {
                println("fps: ${120 / (time.elapsedNow().inWholeMilliseconds / 1000.0)}")
                time = TimeSource.Monotonic.markNow()
            }

            newHoveringNodes.clear()
            if (!rootNode.handleHoverPoppers(0.0, 0.0, newHoveringNodes)) {
                rootNode.handleHover(0.0, 0.0, newHoveringNodes)
            }
            newHoveringIds.clear()
            newHoveringIds.addAll(newHoveringNodes.map { it.id })
            previouslyHoveringNodes.forEach {
                if (!newHoveringIds.contains(it.id)) {
                    it.markNotHovering()
                    kontext.cursorController.unregister(it.id)
                }
            }
            previouslyHoveringNodes.clear()
            previouslyHoveringNodes.addAll(newHoveringNodes)

            kontext.transitionManager.update(dt)

            for (i in kontext.dirtyKNodes.lastIndex downTo 0) {
                dirtyNodes.clear()
                dirtyNodes.addAll(kontext.dirtyKNodes[i].values)
                kontext.dirtyKNodes[i].clear()
                dirtyNodes.forEach {
                    it.beforeRecalculate()
                    it.activeSizingMethod.recalculateSize()
                    it.markClean()
                }
            }

            rootNode.render(RenderContext(kontext.renderingContext, htmlElement, dt), 0.0, 0.0, RenderPhase.CONTENT)
            rootNode.render(RenderContext(kontext.renderingContext, htmlElement, dt), 0.0, 0.0, RenderPhase.POPPERS)

            if (kontext.cursorController.cursor != currentCursor) {
                currentCursor = kontext.cursorController.cursor
                document.body?.style?.cursor = currentCursor.cssName
            }

            if (frames == 1) {
                println("first render: " + start.elapsedNow().inWholeMilliseconds)
            }
            if (frames % 120 == 0) {
                println("took: ${time.elapsedNow().inWholeMilliseconds}ms")
            }
        } catch (e: Exception) {
            printlnerr("Exception in application loop")
            e.printStackTrace()
        } finally {
            window.requestAnimationFrame { this.render(it) }
        }
    }
}