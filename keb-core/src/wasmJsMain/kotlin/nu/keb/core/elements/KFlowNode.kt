package nu.keb.core.elements

import nu.keb.core.RenderContext
import nu.keb.core.utils.SingletonList
import nu.keb.core.utils.asFlattened
import org.w3c.dom.CanvasRenderingContext2D
import kotlin.math.max

class FlowNodeDimensions(
    val continuationLineHeight: Double?,
    val remainingLineWidth: Double,
    val middlePartHeight: Double,
    val lastLineHeight: Double,
    val lastLineWidth: Double,
    val breaksLine: Boolean,
    val firstLineOffset: Double,
) {
    fun fullHeight(): Double {
        return middlePartHeight + lastLineHeight
    }
}

private data class RenderInfo(
    val node: KNode,
    val offsetY: Double,
)

fun <T> KNodeWithChildren<T>.kFlow(modifiers: T? = null, init: KFlowNode.() -> Unit) {
    add(FunctionKElement {
        KFlowNode(it).apply { init.invoke(this) }
    }, modifiers)
}

open class KFlowNode(parentNode: KNode) : AbstractInlineKNode(parentNode), KNodeWithChildren<Unit> {

    private val flowNodes: ArrayList<List<Pair<KNode, Unit?>>> = arrayListOf()
    private var renderNodes: ArrayList<RenderInfo> = arrayListOf()

    override fun add(child: KElement, modifiers: Unit?) {
        val childNode = child.createNode(this)
        flowNodes.add(SingletonList(childNode to null))
        dirty = true
    }

    override fun addCollection(producer: (parent: KNode) -> List<Pair<KNode, Unit?>>) {
        flowNodes.add(producer.invoke(this))
    }

    override fun doCalculateFlowDimensions(
        twoDContext: CanvasRenderingContext2D,
        firstLineWidth: Double,
        fullWidth: Double,
    ): FlowNodeDimensions {
        val newNodesDimensions = ArrayList<FlowNodeDimensions>(flowNodes.size)
        return if (flowNodes.isEmpty()) {
            FlowNodeDimensions(
                0.0,
                firstLineWidth,
                0.0,
                0.0,
                0.0,
                false,
                fullWidth - firstLineWidth,
            )
        } else {
            var remainingWidth = fullWidth
            for (kText in flowNodes.asFlattened()) {
                val flowDimensions = kText.first.sizing(InlineSizingMethod::class).calculateFlowDimensions(twoDContext, remainingWidth, fullWidth)
                remainingWidth = flowDimensions.remainingLineWidth
                newNodesDimensions.add(flowDimensions)
            }

            val newRenderNodes = ArrayList<RenderInfo>(newNodesDimensions.size)
            var offsetY = 0.0
            var lastHeightToAdd = 0.0
            val nodesInLine = ArrayList<Pair<KNode, FlowNodeDimensions>>()
            var isFirstLine = true
            var firstLineHeight: Double? = 0.0
            var breaksLine = false
            for ((childNode, dimensions) in flowNodes.asFlattened().zip(newNodesDimensions)) {
                if (dimensions.continuationLineHeight == null) {
                    breaksLine = true
                    // Continues on a new line, bump y to new line
                    for (pair in nodesInLine) {
                        newRenderNodes.add(RenderInfo(pair.first, offsetY))
                    }
                    val lineHeight = nodesInLine.maxOfOrNull { it.second.lastLineHeight } ?: 0.0
                    if (isFirstLine) {
                        isFirstLine = false
                        firstLineHeight = if (newRenderNodes.isEmpty()) {
                            null
                        } else {
                            lineHeight
                        }
                    }
                    offsetY += lineHeight
                    nodesInLine.clear()
                    if (dimensions.breaksLine) {
                        newRenderNodes.add(RenderInfo(childNode.first, offsetY))
                        offsetY += dimensions.middlePartHeight
                        lastHeightToAdd = dimensions.lastLineHeight
                    } else {
                        nodesInLine.add(childNode.first to dimensions)
                    }
                } else {
                    // Continues on the same line
                    if (dimensions.breaksLine) {
                        breaksLine = true
                        for (pair in nodesInLine) {
                            newRenderNodes.add(RenderInfo(pair.first, offsetY))
                        }
                        newRenderNodes.add(RenderInfo(childNode.first, offsetY))
                        val currentLineHeight = max(nodesInLine.maxOfOrNull { it.second.lastLineHeight } ?: 0.0,
                            dimensions.continuationLineHeight)
                        if (isFirstLine) {
                            isFirstLine = false
                            firstLineHeight = currentLineHeight
                        }
                        offsetY = offsetY + currentLineHeight + dimensions.middlePartHeight
                        lastHeightToAdd = dimensions.lastLineHeight
                        nodesInLine.clear()
                    } else {
                        nodesInLine.add(childNode.first to dimensions)
                    }
                }
            }
            if (nodesInLine.isNotEmpty()) {
                for (pair in nodesInLine) {
                    newRenderNodes.add(RenderInfo(pair.first, offsetY))
                }
                lastHeightToAdd = max(lastHeightToAdd, nodesInLine.maxOfOrNull { it.second.lastLineHeight } ?: 0.0)
            }
            renderNodes = newRenderNodes
            FlowNodeDimensions(
                firstLineHeight,
                remainingWidth,
                offsetY - (firstLineHeight ?: 0.0),
                lastHeightToAdd,
                fullWidth - remainingWidth,
                breaksLine,
                firstLineHeight ?: 0.0,
            )
        }
    }

    override fun handleHoverPoppers(
        x: Double,
        y: Double,
        hoveringNodes: MutableList<KNode>,
    ): Boolean {
        return renderNodes.any {
            it.node.handleHoverPoppers(x, it.offsetY + y, hoveringNodes)
        }
    }

    override fun render(renderContext: RenderContext, x: Double, y: Double, renderPhase: RenderPhase) {
        val newRenderContext = if (parameters.background.isEmpty()) {
            renderContext.copy(background = parameters.background)
        } else {
            renderContext
        }
        renderNodes.forEach { node ->
            node.node.render(newRenderContext, x, y + node.offsetY, renderPhase)
        }
    }

    override fun doHandleHoverChildren(
        x: Double,
        y: Double,
        hoveringNodes: MutableList<KNode>,
    ): Boolean {
        return renderNodes.any { it.node.handleHover(x, y + it.offsetY, hoveringNodes) }
    }

    override fun handleHoverChildrenPoppers(
        x: Double,
        y: Double,
        hoveringNodes: MutableList<KNode>,
    ): Boolean {
        return renderNodes.any { it.node.handleHoverPoppers(x, y + it.offsetY, hoveringNodes) }
    }
}