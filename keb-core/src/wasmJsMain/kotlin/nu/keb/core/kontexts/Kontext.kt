package nu.keb.core

import kotlinx.browser.window
import nu.keb.core.elements.sizingmethods.BlockSizingMethod
import nu.keb.core.elements.BlockToInlineSizingMethod
import nu.keb.core.elements.InlineSizingMethod
import nu.keb.core.elements.sizingmethods.InlineToBlockSizingConverter
import nu.keb.core.elements.KNode
import nu.keb.core.elements.sizingmethods.SizingMethod
import nu.keb.core.elements.parameters.TransitionManager
import nu.keb.core.kontexts.MergableKontextual
import nu.keb.core.state.ReadableState
import nu.keb.core.state.SString
import org.w3c.dom.CanvasRenderingContext2D
import kotlin.reflect.KClass

data class PageState(var mouseX: Int?, var mouseY: Int?, var path: SString)

class KontextualListener<T: Any>(
    val kontextuals: List<Kontextuals>,
    val clazz: KClass<T>,
    var previousState: T? = null,
): ReadableState<T?> {

    var listenerId = 0
    val listeners = mutableMapOf<Int, (T?) -> Unit>()

    init {
        update()
    }

    override fun listen(onModify: (T?) -> Unit): () -> Unit {
        val id = listenerId++
        listeners[id] = onModify
        onModify(previousState)
        return { listeners.remove(id) }
    }

    fun update() {
        val k = getKontextual()
        if (k != previousState) {
            previousState = k
            listeners.forEach { it.value.invoke(k) }
        }
    }
    fun getKontextual(): T? {
        for (item in kontextuals.reversed().drop(1)) {
            val result = item.get(clazz)
            if (result != null) {
                if (result !is MergableKontextual<*>) {
                    return result
                } else {
                    return getMergableKontextual(clazz)
                }
            }
        }
        return null
    }

    private fun <T: Any> getMergableKontextual(clazz: KClass<T>): T? {
        var result: T? = null
        for (item in kontextuals.dropLast(1)) {
            val kontextual = item.get(clazz)
            if (kontextual != null) {
                if (result == null) {
                    result = kontextual
                } else {
                    @Suppress("UNCHECKED_CAST")
                    result = (result as MergableKontextual<T>).merge(kontextual)
                }
            }
        }
        return result
    }

    override fun getValue() = previousState

}

class Kontext private constructor(
    val renderingContext: CanvasRenderingContext2D,
    internal val pageState: PageState,
    val dirtyKNodes: MutableList<HashMap<Int, KNode>>,
    val cursorController: CursorController,
    private val kontextuals: List<Kontextuals>,
    private val kontextualListeners: HashMap<KClass<*>, MutableList<KontextualListener<*>>>,
    val transitionManager: TransitionManager,
    var sizingConverters: Map<KClass<out SizingMethod>, Map<KClass<out SizingMethod>, (sourceSizing: SizingMethod, ownerNode: KNode) -> SizingMethod>> = mapOf(
        InlineSizingMethod::class to mapOf(
            BlockSizingMethod::class to { source: SizingMethod, owner: KNode -> InlineToBlockSizingConverter(source as InlineSizingMethod, owner) }
        ),
        BlockSizingMethod::class to mapOf(
            InlineSizingMethod::class to { source: SizingMethod, _ -> BlockToInlineSizingMethod(source as BlockSizingMethod) }
        )
    ),
) {

    constructor(renderingContext: CanvasRenderingContext2D, path: String) : this(
        renderingContext,
        PageState(null, null, SString(path)),
        ArrayList(),
        CursorController(),
        ArrayList(),
        HashMap(),
        TransitionManager(),
    )

    fun getPath(): SString {
        return pageState.path
    }

    fun getMouseX(): Int? {
        return pageState.mouseX
    }

    fun getMouseY(): Int? {
        return pageState.mouseY
    }

    fun addDirtyNode(node: KNode) {
        while (dirtyKNodes.size <= depth()) {
            dirtyKNodes.add(HashMap())
        }
        dirtyKNodes[depth()][node.id] = node
    }

    @OptIn(ExperimentalWasmJsInterop::class)
    fun navigate(path: String) {
        val absolutePath = if (path.startsWith("/")) {
            path
        } else {
            (this.pageState.path.value + "/" + path).replace("//", "/")
        }
        this.pageState.path.value = absolutePath
        window.history.pushState(null, absolutePath, absolutePath)
    }

    fun pushKontextuals(): Kontext = Kontext(
        renderingContext,
        pageState,
        dirtyKNodes,
        cursorController,
        kontextuals.plus(Kontextuals()),
        kontextualListeners,
        transitionManager,
        sizingConverters,
    )

    fun depth() = kontextuals.size

    fun kontextual(value: Any) {
        kontextuals.last().put(value)
        kontextualListeners[value::class]?.forEach { it.update() }
    }

    fun <T: Any> kontextual(type: KClass<T>): ReadableState<T?> {
        val listener = KontextualListener(kontextuals, type)
        kontextualListeners.getOrPut(type) { ArrayList() }.add(listener)
        return listener
    }

    fun <S: SizingMethod> sizingConverter(source: SizingMethod, target: KClass<S>, ownerNode: KNode): S {
        val result = sizingConverters.entries
            .find { (key, value) -> key.isInstance(source) }
            ?.value
            ?.get<KClass<out SizingMethod>, (SizingMethod, KNode) -> SizingMethod>(target)
            ?.invoke(source, ownerNode)
        if (result == null) {
            throw IllegalStateException("Found no sizing converter from ${source::class.simpleName} to ${target.simpleName}")
        } else {
            @Suppress("UNCHECKED_CAST")
            return result as S
        }
    }

}
