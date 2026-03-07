package nu.keb.core.elements

interface KElement {
    fun createNode(parent: KNode): KNode
}

class FunctionKElement(val creator: (parent: KNode) -> KNode): KElement {
    override fun createNode(parent: KNode): KNode = creator(parent)
}
