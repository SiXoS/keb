import nu.keb.core.elements.computational.FormatNode
import nu.keb.core.elements.computational.FormatTextNode
import nu.keb.core.elements.computational.Tag
import nu.keb.core.elements.computational.TaggedFormatNode
import nu.keb.core.elements.computational.TextFormatter
import kotlin.test.Test
import kotlin.test.assertEquals

class KFormatterTest {

    @Test
    fun testSingleTag() {
        testParse(
            "Hello <b>world</b>!",
            mutableListOf(
                FormatTextNode("Hello "),
                TaggedFormatNode(Tag("b", emptyMap()), mutableListOf(FormatTextNode("world"))),
                FormatTextNode("!"),
            )
        )
    }

    @Test
    fun testNestedTag() {
        testParse(
            "Hello <b>world! <u>How</u> are you</b>doing?",
            mutableListOf(
                FormatTextNode("Hello "),
                TaggedFormatNode(
                    Tag("b", emptyMap()),
                    mutableListOf(
                        FormatTextNode("world! "),
                        TaggedFormatNode(Tag("u", emptyMap()), mutableListOf(FormatTextNode("How"))),
                        FormatTextNode(" are you"),
                    )
                ),
                FormatTextNode("doing?"),
            )
        )
    }

    @Test
    fun tagsInSequence() {
        testParse(
            "Hello <b>world!</b> <u>How</u> are <b>you</b>doing?",
            mutableListOf(
                FormatTextNode("Hello "),
                TaggedFormatNode(Tag("b", emptyMap()), mutableListOf(FormatTextNode("world!"))),
                FormatTextNode(" "),
                TaggedFormatNode(Tag("u", emptyMap()), mutableListOf(FormatTextNode("How"))),
                FormatTextNode(" are "),
                TaggedFormatNode(Tag("b", emptyMap()), mutableListOf(FormatTextNode("you"))),
                FormatTextNode("doing?"),
            )
        )
    }

    @Test
    fun testSingleTagWithAttributes() {
        testParse(
            """Hello <b weight="700" header>world</b>!""",
            mutableListOf(
                FormatTextNode("Hello "),
                TaggedFormatNode(Tag("b", mapOf("weight" to "700", "header" to null)), mutableListOf(FormatTextNode("world"))),
                FormatTextNode("!"),
            )
        )
    }

    @Test
    fun testWeirdSpacings() {
        testParse(
            """Hello <  b weight  = "  700"   >world<   /   b  >!""",
            mutableListOf(
                FormatTextNode("Hello "),
                TaggedFormatNode(Tag("b", mapOf("weight" to "  700")), mutableListOf(FormatTextNode("world"))),
                FormatTextNode("!"),
            )
        )
    }

    @Test
    fun testEscapeQuoteInAttribute() {
        testParse(
            """Hello <b weight="7\"00">world</b>!""",
            mutableListOf(
                FormatTextNode("Hello "),
                TaggedFormatNode(Tag("b", mapOf("weight" to """7"00""")), mutableListOf(FormatTextNode("world"))),
                FormatTextNode("!"),
            )
        )
    }

    @Test
    fun testAttributeEqualsButNoString() {
        testParse(
            """Hello <b weight=>world</b>!""",
            mutableListOf(
                FormatTextNode("Hello "),
                TaggedFormatNode(Tag("b", mapOf("weight" to null)), mutableListOf(FormatTextNode("world"))),
                FormatTextNode("!"),
            )
        )
    }

    @Test
    fun testAttributeValueNoQuotes() {
        testParse(
            """Hello <b weight=700>world</b>!""",
            mutableListOf(
                FormatTextNode("Hello "),
                TaggedFormatNode(Tag("b", mapOf("weight" to null, "700" to null)), mutableListOf(FormatTextNode("world"))),
                FormatTextNode("!"),
            )
        )
    }

    @Test
    fun testNoClosingTag() {
        testParse(
            """Hello <b>world!""",
            mutableListOf(
                FormatTextNode("Hello "),
                TaggedFormatNode(Tag("b", mapOf()), mutableListOf(FormatTextNode("world!"))),
            )
        )
    }

    fun testParse(input: String, expected: MutableList<FormatNode>) {
        val formatter = TextFormatter()
        formatter.update(input)
        val expected = TaggedFormatNode(
            Tag("root", mapOf()),
            expected,
        )
        assertEquals(expected, formatter.rootNode)
    }

}