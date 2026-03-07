package nu.keb.core.elements.sizingmethods

enum class Corner {
    TOP_LEFT,
    TOP_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_RIGHT,
}

interface SizingMethod {
    fun recalculateSize()
    fun mouseIsOver(x: Double, y: Double): Boolean
    fun getCorner(corner: Corner): Pair<Double, Double>
}