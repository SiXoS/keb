package nu.keb.core.elements

import nu.keb.core.RenderContext
import nu.keb.core.elements.sizingmethods.BlockSizingMethodImpl
import nu.keb.core.elements.sizingmethods.BlockSizingSubject
import nu.keb.core.elements.sizingmethods.NodeSize

abstract class AbstractSquareKNode(
    parent: KNode,
) : KNode(parent, EmptyNodeSizingMethod()), BlockSizingSubject {

    private var blockSizing: BlockSizingMethodImpl<AbstractSquareKNode> = BlockSizingMethodImpl(this)
    private var scrollController: ScrollController? = null

    init {
        sizingMethod = blockSizing
    }

    fun wrapWidth() {
        blockSizing.overriddenWidth = WrapDimensions(null)
        dirty = true
    }

    fun wrapHeight() {
        blockSizing.overriddenHeight = WrapDimensions(null)
        dirty = true
    }

    fun fillWidth(width: Double) {
        blockSizing.overriddenWidth = FillDimensions(width)
        dirty = true
    }

    fun fillHeight(height: Double) {
        blockSizing.overriddenHeight = FillDimensions(height)
        dirty = true
    }

    fun nodeSize(): NodeSize {
        return blockSizing.nodeSize
    }

    fun scrollable(isScrollable: Boolean) {
        blockSizing.scrollable = isScrollable
    }

    override fun setScrollableActive(active: Boolean) {
        if (scrollController == null && active) {
            scrollController = ScrollController(hoverState(), blockSizing.nodeSize)
        }
        scrollController?.registerScrollHeight(active)
    }

    override fun render(
        renderContext: RenderContext,
        x: Double,
        y: Double,
        renderPhase: RenderPhase,
    ) {
        when (renderPhase) {
            RenderPhase.CONTENT -> renderContent(renderContext, x, y)
            RenderPhase.POPPERS -> renderPoppers(renderContext, x, y)
        }
    }

    fun renderContent(renderContext: RenderContext, x: Double, y: Double) {
        val twoDContext = renderContext.canvasContext
        parameters.background.render(
            x,
            y,
            blockSizing.nodeSize.width,
            blockSizing.nodeSize.height,
            parameters.borderRadius,
            parameters.dropShadow,
            twoDContext
        )
        parameters.shadow.render(
            x,
            y,
            blockSizing.nodeSize.width,
            blockSizing.nodeSize.height,
            parameters.borderRadius,
            twoDContext
        )
        twoDContext.save()
        twoDContext.beginPath()
        twoDContext.rect(x, y, blockSizing.nodeSize.width, blockSizing.nodeSize.height)
        twoDContext.clip()
        val nextRenderContext = scrollController?.update(renderContext, x, y) ?: renderContext
        doRender(
            nextRenderContext,
            paddedXPosition(x),
            paddedYPosition(y),
            RenderPhase.CONTENT
        )
        twoDContext.restore()
        parameters.border.render(
            x,
            y,
            blockSizing.nodeSize.width,
            blockSizing.nodeSize.height,
            parameters.borderRadius,
            twoDContext
        )
    }

    fun renderPoppers(renderContext: RenderContext, x: Double, y: Double) {
        if (poppers != null && poppers!!.isNotEmpty()) {
            poppers!!.render(renderContext, x, y)
        }
        var nextRenderContext = renderContext
        if (scrollController != null) {
            nextRenderContext = scrollController!!.update(renderContext, x, y)
            renderContext.canvasContext.save()
            renderContext.canvasContext.beginPath()
            renderContext.canvasContext.rect(x, y, blockSizing.nodeSize.width, blockSizing.nodeSize.height)
            renderContext.canvasContext.clip()
        }
        doRender(nextRenderContext, paddedXPosition(x), paddedYPosition(y), RenderPhase.POPPERS)
        if (scrollController != null) {
            renderContext.canvasContext.restore()
        }
    }

    override fun handleHoverPoppers(
        x: Double,
        y: Double,
        hoveringNodes: MutableList<KNode>,
    ): Boolean {
        if (scrollController == null || blockSizing.mouseIsOver(x, y)) {
            if (poppers?.handleHover(x, y, hoveringNodes) ?: false) {
                return true
            }
            return handleHoverChildrenPoppers(paddedXPosition(x), paddedYPosition(y), hoveringNodes)
        } else {
            return false
        }
    }

    override fun doHandleHoverChildren(
        x: Double,
        y: Double,
        hoveringNodes: MutableList<KNode>,
    ): Boolean {
        return handleHoverChildren(paddedXPosition(x), paddedYPosition(y), hoveringNodes)
    }

    abstract fun handleHoverChildren(x: Double, y: Double, hoveringNodes: MutableList<KNode>): Boolean

    private fun paddedXPosition(x: Double): Double = x + (parameters.padding.left.value)
    private fun paddedYPosition(y: Double): Double =
        y - (scrollController?.getScrollTop() ?: 0.0) + (parameters.padding.top.value)

    abstract fun doRender(renderContext: RenderContext, x: Double, y: Double, renderPhase: RenderPhase)
}