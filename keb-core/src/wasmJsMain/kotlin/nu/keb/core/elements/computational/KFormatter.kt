package nu.keb.core.elements.computational

import nu.keb.core.elements.FunctionKElement
import nu.keb.core.elements.KFlowNode
import nu.keb.core.elements.KNode
import nu.keb.core.elements.KNodeWithChildren
import nu.keb.core.elements.kFlow
import nu.keb.core.elements.kText
import nu.keb.core.printlnerr
import nu.keb.core.state.SString

fun <T> KNodeWithChildren<T>.kFormatter(formatter: TextFormatter, text: SString) {
    this.addCollection {
        val formatter = KFormatter<T>(it, text)
        formatter.nodeCollection
    }
}

open class KFormatter<T>(val parent: KNode, text: SString) {

    init {
        text.listen { this.update(it) }
    }

    val nodeCollection = ArrayList<Pair<KNode, T?>>()
    val textFormatter = TextFormatter()

    fun update(newText: String) {
        nodeCollection.clear()
        textFormatter.update(newText)
        val newNodes = mapNodes(textFormatter.rootNode, parent)
        nodeCollection.add(newNodes to null)
        parent.markDirty()
    }

    fun mapNodes(tagNode: TaggedFormatNode, parentNode: KNode): KFlowNode {
        val flowNode = KFlowNode(parentNode)
        applyTag(flowNode, tagNode)
        tagNode.nodes.forEach { subNode ->
            when (subNode) {
                is FormatTextNode -> flowNode.kText(subNode.text)
                is TaggedFormatNode -> flowNode.add(FunctionKElement { mapNodes(subNode, it) })
            }
        }
        return flowNode
    }

    fun applyTag(flowNode: KNode, root: TaggedFormatNode) {
        if (root.tag.name == "b") {
            flowNode.font(weight = 700.0)
        }
    }

}

sealed class FormatNode

data class FormatTextNode(val text: String) : FormatNode()
data class TaggedFormatNode(val tag: Tag, val nodes: MutableList<FormatNode> = ArrayList()) : FormatNode()

class TextFormatter() {

    var rootNode = TaggedFormatNode(Tag("root", mapOf()))

    fun update(newString: String) {
        rootNode = TaggedFormatNode(Tag("root", mapOf()))
        update(newString.iterator(), rootNode)
    }

    private fun update(iterator: CharIterator, parent: TaggedFormatNode) {
        var currentText = StringBuilder()
        var escaping = false
        while (iterator.hasNext()) {
            val c = iterator.next()
            if (escaping) {
                currentText = currentText.append(c)
                escaping = false
            } else if (c == '\\') {
                escaping = true
            } else if (c == '<') {
                if (currentText.isNotEmpty()) {
                    parent.nodes.add(FormatTextNode(currentText.toString()))
                    currentText.clear()
                }
                val tag = parseOpenedTag(iterator)
                if (tag != null) {
                    val taggedNode = TaggedFormatNode(tag)
                    parent.nodes.add(taggedNode)
                    update(iterator, taggedNode)
                } else { // Tag closed
                    return
                }
            } else {
                currentText.append(c)
            }
        }
        if (currentText.isNotEmpty()) {
            parent.nodes.add(FormatTextNode(currentText.toString()))
        }
    }

    private fun parseOpenedTag(iterator: CharIterator): Tag? {
        var state = TagParseState.FindingName
        var name = StringBuilder()
        var attributeName = StringBuilder()
        var attributeValue = StringBuilder()
        var attributes = HashMap<String, String?>()
        while (iterator.hasNext()) {
            var c = iterator.next()
            when (state) {
                TagParseState.FindingName -> {
                    if (c == '/') {
                        while (iterator.hasNext() && c != '>') {
                            c = iterator.next()
                        }
                        return null
                    } else if (!c.isWhitespace()) {
                        state = TagParseState.Name
                        name.append(c)
                    }
                }
                TagParseState.Name -> {
                    if (c.isWhitespace()) {
                        state = TagParseState.FindingEndOrAttribute
                    } else if (c == '>') {
                        return Tag(name.toString(), attributes)
                    } else {
                        name.append(c)
                    }
                }
                TagParseState.FindingEndOrAttribute -> {
                    if (!c.isWhitespace()) {
                        if (c == '>') {
                            return Tag(name.toString(), attributes)
                        } else {
                            attributeName.clear()
                            attributeName.append(c)
                            state = TagParseState.AttributeName
                        }
                    }
                }
                TagParseState.AttributeName -> {
                    if (c.isWhitespace()) {
                        state = TagParseState.FindingAttributeEquals
                    } else if (c == '=') {
                        state = TagParseState.FindingAttributeValue
                    } else if (c == '>') {
                        attributes.put(attributeName.toString(), null)
                        return Tag(name.toString(), attributes)
                    } else {
                        attributeName.append(c)
                    }
                }
                TagParseState.FindingAttributeEquals -> {
                    if (c == '=') {
                        state = TagParseState.FindingAttributeValue
                    } else if (c == '>') {
                        attributes.put(attributeName.toString(), null)
                        return Tag(name.toString(), attributes)
                    } else if (!c.isWhitespace()) {
                        attributes.put(attributeName.toString(), null)
                        attributeName.clear()
                        attributeName.append(c)
                        state = TagParseState.AttributeName
                    }
                }
                TagParseState.FindingAttributeValue -> {
                    if (c == '"') {
                        state = TagParseState.AttributeStringValue
                        attributeValue.clear()
                    } else if (!c.isWhitespace()) {
                        printlnerr("Expected whitespace or '\"' when parsing attribute value for tag ${name}, got $c")
                        attributes.put(attributeName.toString(), null)
                        if (c == '>') {
                            return Tag(name.toString(), attributes)
                        } else {
                            attributeName.clear()
                            attributeName.append(c)
                            state = TagParseState.AttributeName
                        }
                    }
                }
                TagParseState.AttributeStringValue -> {
                    if (c == '\\' && iterator.hasNext()) {
                        c = iterator.next()
                        attributeValue.append(c)
                    } else if (c == '"') {
                        attributes.put(attributeName.toString(), attributeValue.toString())
                        state = TagParseState.FindingEndOrAttribute
                    } else {
                        attributeValue.append(c)
                    }
                }
            }
        }
        printlnerr("Unexpected end of string when parsing tag $name")
        return Tag(name.toString(), attributes)
    }

}

data class Tag(val name: String, val attributes: Map<String, String?>)

private enum class TagParseState {
    FindingName,
    Name,
    FindingEndOrAttribute,
    AttributeName,
    FindingAttributeEquals,
    FindingAttributeValue,
    AttributeStringValue,
}