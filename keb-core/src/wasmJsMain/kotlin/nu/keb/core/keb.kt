package nu.keb.core

import kotlinx.browser.document
import kotlinx.browser.window
import nu.keb.core.elements.FillDimensions
import nu.keb.core.elements.KElement
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.HTMLCanvasElement

@OptIn(ExperimentalWasmJsInterop::class)
fun startKeb(root: KElement) {
    val element = document.getElementById("gl-canvas") as HTMLCanvasElement
    var width = document.body?.offsetWidth!!
    var height = document.body?.offsetHeight!!
    element.width = width
    element.height = height
    val gl = element.getContext("2d") as CanvasRenderingContext2D

    renderingContext = gl

    document.body?.onresize = {
        width = document.body?.offsetWidth!!
        height = document.body?.offsetHeight!!
        if (width > element.width) {
            element.width = element.width*2
        }
        if (height > element.height) {
            element.height = element.height*2
        }
        root.calculateWidth(FillDimensions(width.toDouble()), gl)
        root.calculateHeight(FillDimensions(height.toDouble()), gl)
        root.afterCalculateSize()
    }

    window.setInterval({
        root.calculateWidth(FillDimensions(width.toDouble()), gl)
        root.calculateHeight(FillDimensions(height.toDouble()), gl)
        root.afterCalculateSize()
        for (kElement in dirtyKElements) {
            kElement.recalculateSize()
        }
        dirtyKElements.clear()
        gl.clearRect(0.0, 0.0, width.toDouble(), height.toDouble())
        root.render(gl, 0.0, 0.0)
        null
    }, 50)
}