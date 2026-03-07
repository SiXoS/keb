package nu.keb.core.elements

interface KNodeWithChildren<T> {

   fun add(child: KElement, modifiers: T? = null)

   fun addCollection(producer: (parent: KNode) -> List<Pair<KNode, T?>>)

}