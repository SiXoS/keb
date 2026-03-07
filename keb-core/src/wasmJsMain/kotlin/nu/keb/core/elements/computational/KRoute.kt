package nu.keb.core.elements.computational

import nu.keb.core.RenderContext
import nu.keb.core.elements.EmptyNodeSizingMethod
import nu.keb.core.elements.FunctionKElement
import nu.keb.core.elements.KElement
import nu.keb.core.elements.KNode
import nu.keb.core.elements.KNodeWithChildren
import nu.keb.core.elements.RenderPhase
import nu.keb.core.elements.sizingmethods.SizingMethod
import nu.keb.core.state.states
import kotlin.collections.HashMap

sealed class Route

class FallbackRoute : Route()

class PathRoute(val path: String) : Route()

fun <T> KNodeWithChildren<T>.kRoute(modifier: T? = null, init: KRouteNode.() -> Unit) {
    add(FunctionKElement { parent -> KRouteNode(parent).also { init.invoke(it) } }, modifier)
}

data class UnconsumedPath(val path: List<String>)

class KRouteNode(parent: KNode) : KNode(parent, EmptyNodeSizingMethod()), KNodeWithChildren<Route> {

    var activeElement: KNode? = null
    var oldElement = true
    var fallback: KElement? = null
    val children = HashMap<String, KElement>()
    var path: String? = null

    init {
        states(kontext.kontextual(UnconsumedPath::class), kontext.pageState.path) { unconsumedPath, globalPath ->
            update(unconsumedPath, globalPath)
        }
    }

    override fun beforeRecalculate() {
        if (updateActiveElement()) {
            parent?.markDirty()
        }
    }

    fun update(unconsumedPath: UnconsumedPath?, globalPath: String) {
        val oldPath = path
        val splitPath = unconsumedPath?.path ?: globalPath.split('/').filter { it.isNotBlank() }
        val rest = if (splitPath.isNotEmpty() && children.containsKey(splitPath[0])) {
            path = splitPath[0]
            UnconsumedPath(splitPath.drop(1))
        } else {
            path = null
            UnconsumedPath(splitPath)
        }
        if (path != oldPath) {
            kontext.kontextual(rest)
            dirty = true
            oldElement = true
        }
    }

    override fun add(child: KElement, modifiers: Route?) {
        val route = modifiers ?: FallbackRoute()
        when (route) {
            is FallbackRoute -> fallback = child
            is PathRoute -> children[route.path] = child
        }
        update(kontext.kontextual(UnconsumedPath::class).getValue(), kontext.pageState.path.getValue())
        dirty = true
    }

    override fun addCollection(producer: (parent: KNode) -> List<Pair<KNode, Route?>>) {
        TODO("Not yet implemented")
    }

    private fun updateActiveElement(): Boolean {
        if (oldElement) {
            activeElement = if (path != null) {
                children[path]?.createNode(this) ?: fallback?.createNode(this)
            } else {
                fallback?.createNode(this)
            }
            activeElement?.let { sizingMethod = it.sizingMethod }
            oldElement = false
            return true
        }
        return false
    }

    override fun render(renderContext: RenderContext, x: Double, y: Double, renderPhase: RenderPhase) {
        activeElement?.render(renderContext, x, y, renderPhase)
    }

    override fun doHandleHoverChildren(
        x: Double,
        y: Double,
        hoveringNodes: MutableList<KNode>,
    ): Boolean {
        return activeElement?.handleHover(x, y, hoveringNodes) ?: false
    }

    override fun handleHoverChildrenPoppers(
        x: Double,
        y: Double,
        hoveringNodes: MutableList<KNode>,
    ): Boolean {
        return activeElement?.handleHoverPoppers(x, y, hoveringNodes) ?: false
    }

    override fun handleHoverPoppers(
        x: Double,
        y: Double,
        hoveringNodes: MutableList<KNode>,
    ): Boolean {
        return activeElement?.handleHoverPoppers(x, y, hoveringNodes) ?: false
    }
}