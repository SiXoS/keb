package nu.keb.core.elements.decorations

enum class CursorType(val cssName: String) {
    DEFAULT("default"),
    POINTER("pointer"),
    TEXT("text"),
    HAND("grab"),
    CLOSED_HAND("grabbing")
}
