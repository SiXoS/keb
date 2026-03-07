package nu.keb.core

import nu.keb.core.elements.decorations.CursorType

class CursorController {

    val cursorRequests = ArrayList<Pair<Int, CursorType>>()
    var cursor: CursorType = CursorType.DEFAULT
        private set

    fun register(kElementId: Int, cursorRequest: CursorType) {
        unregister(kElementId)
        cursorRequests.add(kElementId to cursorRequest)
        cursor = getCursorInternal()
    }

    fun unregister(kElementId: Int) {
        cursorRequests.removeAll { it.first == kElementId }
        cursor = getCursorInternal()
    }

    private fun getCursorInternal(): CursorType {
        if (cursorRequests.isEmpty()) {
            return CursorType.DEFAULT
        }
        return cursorRequests.last().second
    }

}