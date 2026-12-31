package wiki.ecohub.ecoquests

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.ecoquests.quests.model.fillFrom

class TaskSelectionTest {
    private fun fill(saved: List<String>, pool: List<String>, amount: Int) =
        saved.fillFrom(pool, amount) { it.first() }

    @Test
    fun `fills missing elements`() {
        val filled = fill(saved = listOf("a1"), pool = listOf("a2", "b1", "c1"), amount = 3)

        assertEquals("a1", filled.first())
        assertEquals(setOf("a1", "b1", "c1"), filled.toSet())
    }

    @Test
    fun `never repeats a saved key`() {
        assertEquals(listOf("a1"), fill(saved = listOf("a1"), pool = listOf("a2"), amount = 2))
    }

    @Test
    fun `keeps a full list`() {
        val saved = listOf("a1", "b1")

        assertEquals(saved, fill(saved, pool = listOf("c1"), amount = 2))
    }

    @Test
    fun `keeps a list over the amount`() {
        val saved = listOf("a1", "b1")

        assertEquals(saved, fill(saved, pool = listOf("c1"), amount = 1))
    }

    @Test
    fun `fills an empty list`() {
        val pool = listOf("a1", "b1", "c1")
        val filled = fill(saved = emptyList(), pool = pool, amount = 2)

        assertEquals(2, filled.toSet().size)
        assertTrue(pool.containsAll(filled))
    }
}
