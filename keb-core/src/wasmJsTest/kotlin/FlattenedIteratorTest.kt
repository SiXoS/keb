import nu.keb.core.utils.asFlattened
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FlattenedIteratorTest {

    @Test
    fun empty() {
        val empty = emptyList<List<String>>()
        val flattenedIterator = empty.asFlattened().iterator()
        assertFalse(flattenedIterator.hasNext())
        assertFails { flattenedIterator.next() }
    }

    @Test
    fun singleListWithSingleItem() {
        val empty = listOf(listOf("a"))
        val flattenedIterator = empty.asFlattened().iterator()
        assertTrue(flattenedIterator.hasNext())
        assertEquals("a", flattenedIterator.next())
        assertFalse(flattenedIterator.hasNext())
        assertFails { flattenedIterator.next() }
    }

    @Test
    fun `a few lists with a few items`() {
        val empty = listOf(listOf("a", "b"), listOf(), listOf("c", "d", "e"))
        val flattenedIterator = empty.asFlattened().iterator()
        assertTrue(flattenedIterator.hasNext())
        assertEquals("a", flattenedIterator.next())
        assertTrue(flattenedIterator.hasNext())
        assertEquals("b", flattenedIterator.next())
        assertTrue(flattenedIterator.hasNext())
        assertEquals("c", flattenedIterator.next())
        assertTrue(flattenedIterator.hasNext())
        assertEquals("d", flattenedIterator.next())
        assertTrue(flattenedIterator.hasNext())
        assertEquals("e", flattenedIterator.next())
        assertFalse(flattenedIterator.hasNext())
        assertFails { flattenedIterator.next() }
    }

}