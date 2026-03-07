package nu.keb.core

import org.w3c.dom.CanvasRenderingContext2D

@OptIn(ExperimentalWasmJsInterop::class)
fun roundedRect(
    x: Double,
    y: Double,
    width: Double,
    height: Double,
    radiusTopLeft: Double,
    radiusTopRight: Double,
    radiusBottomRight: Double,
    radiusBottomLeft: Double,
    twoDContext: CanvasRenderingContext2D,
): Unit =
    js("twoDContext.roundRect(x, y, width, height, [radiusTopLeft, radiusTopRight, radiusBottomRight, radiusBottomLeft])")

@OptIn(ExperimentalWasmJsInterop::class)
fun printlnerr(message: String): Unit =
    js("console.error(message)")