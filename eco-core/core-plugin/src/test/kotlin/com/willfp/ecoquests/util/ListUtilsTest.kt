package com.willfp.ecoquests.util

import org.junit.jupiter.api.Test
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ListUtilsTest {
    private fun fill(saved: List<String>, pool: List<String>, amount: Int) =
        saved.fillFrom(pool, amount) { it.first() }

    @Test
    fun `fills missing elements`() {
        val filled = fill(saved = listOf("a1"), pool = listOf("a2", "b1", "c1"), amount = 3)

        assertEquals(expected = "a1", actual = filled.first())
        assertEquals(expected = setOf("a1", "b1", "c1"), actual = filled.toSet())
    }

    @Test
    fun `never repeats a saved key`() {
        assertEquals(
            expected = listOf("a1"),
            actual = fill(saved = listOf("a1"), pool = listOf("a2"), amount = 2)
        )
    }

    @Test
    fun `keeps a full list`() {
        val saved = listOf("a1", "b1")

        assertEquals(expected = saved, actual = fill(saved, pool = listOf("c1"), amount = 2))
    }

    @Test
    fun `keeps a list over the amount`() {
        val saved = listOf("a1", "b1")

        assertEquals(expected = saved, actual = fill(saved, pool = listOf("c1"), amount = 1))
    }

    @Test
    fun `same seed picks the same`() {
        val pool = (1..20).toList()

        assertEquals(expected = pool.randomlyPick(5, Random(7)), actual = pool.randomlyPick(5, Random(7)))
    }

    @Test
    fun `fills an empty list`() {
        val pool = listOf("a1", "b1", "c1")
        val filled = fill(saved = emptyList(), pool = pool, amount = 2)

        assertEquals(expected = 2, actual = filled.toSet().size)
        assertTrue(pool.containsAll(filled))
    }
}
