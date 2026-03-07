package nu.keb.core.elements

import nu.keb.core.Kontext
import nu.keb.core.RenderContext
import nu.keb.core.elements.decorations.CursorType
import nu.keb.core.elements.parameters.TransitionDefinition
import nu.keb.core.elements.parameters.TransitionParameter
import nu.keb.core.elements.sizingmethods.SizingMethod
import nu.keb.core.state.ReadableState
import nu.keb.core.state.SBoolean
import kotlin.reflect.KClass

private var kElementId = 0

abstract class KNode(
    val kontext: Kontext,
    sizingMethod: SizingMethod,
    val parent: KNode? = null,
    val parameters: KElementParameters = KElementParameters(parent?.parameters),
) : ParameterSetter by parameters {

    constructor(parent: KNode, sizingMethod: SizingMethod) : this(parent.kontext.pushKontextuals(), sizingMethod, parent)

    internal var activeSizingMethod: SizingMethod = sizingMethod
    var sizingMethod: SizingMethod = sizingMethod
        protected set(value) {
            activeSizingMethod = value
            field = value
        }

    val id = kElementId++
    var name: String? = null
        private set
    fun name(name: String) {
        this.name = name
    }

    private val isHovering = SBoolean(false)
    protected var dirty = true
        set(value) {
            if (value) {
                kontext.addDirtyNode(this)
            }
            field = value
        }

    protected var poppers: Poppers? = null

    private var mouseController: MouseController? = null
    var ignoreMouseEvents = false

    init {
        parameters.initiate(isHovering, { dirty = true })
    }

    fun markDirty() {
        dirty = true
    }
    internal fun markClean() {
        dirty = false
    }
    fun markNotHovering() {
        isHovering.value = false
    }

    fun hoverState(): ReadableState<Boolean> = isHovering

    fun transition(definition: TransitionDefinition, vararg transitionParameters: TransitionParameter) {
        transitionParameters.flatMap { parameters.toParameterValues(it) }
            .forEach { it.transitionFactory = kontext.transitionManager.add(definition) }
    }

    fun pushPopper(kElement: KElement, category: KClass<*>? = null) {
        if (poppers == null) {
            poppers = Poppers(this)
        }
        poppers!!.push(kElement, category)
    }

    fun pushHoverPopper(
        kElement: KElement,
        keepOpenOnPopperHover: Boolean = true,
        gracePeriodMs: Int = 200,
        category: KClass<*>? = null,
    ) {
        if (poppers == null) {
            poppers = Poppers(this)
        }
        poppers!!.pushHoverPopper(kElement, keepOpenOnPopperHover, gracePeriodMs, category)
    }

    fun pushTogglePopper(popper: KElement, closeOnClickOutside: Boolean = true, category: KClass<*>? = null) {
        if (poppers == null) {
            poppers = Poppers(this)
        }
        poppers!!.pushTogglePopper(popper, closeOnClickOutside, category)
    }

    fun closePoppers() {
        poppers?.clear()
    }

    fun onMouseButton(handler: MouseButtonHandler): () -> Unit {
        if (mouseController == null) {
            mouseController = MouseController(isHovering)
        }
        return mouseController!!.onMouseButton(handler)
    }

    fun onClick(handler: () -> Unit): () -> Unit {
        return onMouseButton { if (it.button is LeftMouseButton && it.type == MouseButtonType.CLICK) {
            handler()
        } }
    }

    fun <S: SizingMethod> sizing(requestedSizingMethod: KClass<S>): S {
        if (requestedSizingMethod.isInstance(activeSizingMethod)) {
            @Suppress("UNCHECKED_CAST")
            return activeSizingMethod as S
        }
        activeSizingMethod = if (requestedSizingMethod.isInstance(sizingMethod)) {
            sizingMethod
        } else {
            kontext.sizingConverter(sizingMethod, requestedSizingMethod, this)
        }
        @Suppress("UNCHECKED_CAST")
        return activeSizingMethod as S
    }

    fun handleHover(x: Double, y: Double, hoveringNodes: MutableList<KNode>): Boolean {
        if (!ignoreMouseEvents && activeSizingMethod.mouseIsOver(x, y)) {
            doHandleHoverChildren(x, y, hoveringNodes)
            isHovering.value = true
            hoveringNodes.add(this)
            if (parameters.cursor.value != CursorType.DEFAULT) {
                kontext.cursorController.register(id, parameters.cursor.value)
            }
            return true
        } else {
            return false
        }
    }

    open fun beforeRecalculate() {}
    abstract fun handleHoverPoppers(x: Double, y: Double, hoveringNodes: MutableList<KNode>): Boolean
    abstract fun render(renderContext: RenderContext, x: Double, y: Double, renderPhase: RenderPhase)
    protected abstract fun doHandleHoverChildren(x: Double, y: Double, hoveringNodes: MutableList<KNode>): Boolean
    protected abstract fun handleHoverChildrenPoppers(x: Double, y: Double, hoveringNodes: MutableList<KNode>): Boolean
}