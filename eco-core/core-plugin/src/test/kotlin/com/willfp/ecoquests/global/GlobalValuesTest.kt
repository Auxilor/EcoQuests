package com.willfp.ecoquests.global

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GlobalValuesTest {
    @Test
    fun `xp survives saving`() {
        val xp = GlobalXp(epoch = 3, amount = 12.5)

        assertEquals(expected = xp, actual = GlobalXp.parse(xp.serialize()))
    }

    @Test
    fun `large xp survives saving`() {
        val xp = GlobalXp(epoch = 0, amount = 123_456_789_012.0)

        assertEquals(expected = xp, actual = GlobalXp.parse(xp.serialize()))
    }

    @Test
    fun `xp of another epoch is 0`() {
        val saved = GlobalXp(epoch = 1, amount = 50.0).serialize()

        assertEquals(expected = 50.0, actual = GlobalXp.amountIn(epoch = 1, value = saved))
        assertEquals(expected = 0.0, actual = GlobalXp.amountIn(epoch = 2, value = saved))
    }

    @Test
    fun `unsaved xp is 0`() {
        assertEquals(expected = 0.0, actual = GlobalXp.amountIn(epoch = 0, value = ""))
    }

    @Test
    fun `goal keeps its expression`() {
        val goal = GlobalGoal(epoch = 2, amount = 100.0, expression = "%a:b% * 10")

        assertEquals(expected = goal, actual = GlobalGoal.parse(goal.serialize()))
    }

    @Test
    fun `malformed goal is ignored`() {
        assertNull(GlobalGoal.parse(""))
        assertNull(GlobalGoal.parse("1:100.0"))
    }
}
