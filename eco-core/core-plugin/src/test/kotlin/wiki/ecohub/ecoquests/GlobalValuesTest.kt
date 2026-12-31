package wiki.ecohub.ecoquests

import wiki.ecohub.ecoquests.global.model.GlobalGoal
import wiki.ecohub.ecoquests.global.model.GlobalRound
import wiki.ecohub.ecoquests.global.model.GlobalXp
import wiki.ecohub.ecoquests.global.model.isReached
import wiki.ecohub.ecoquests.global.model.withXp
import wiki.ecohub.ecoquests.global.model.withoutEpoch
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GlobalValuesTest {
    @Test
    fun `xp survives saving`() {
        val xp = GlobalXp(epoch = 3, amount = 12.5)

        assertEquals(xp, GlobalXp.parse(xp.serialize()))
    }

    @Test
    fun `large xp survives saving`() {
        val xp = GlobalXp(epoch = 0, amount = 123_456_789_012.0)

        assertEquals(xp, GlobalXp.parse(xp.serialize()))
    }

    @Test
    fun `xp of another epoch is 0`() {
        val saved = GlobalXp(epoch = 1, amount = 50.0).serialize()

        assertEquals(50.0, GlobalXp.amountIn(epoch = 1, value = saved))
        assertEquals(0.0, GlobalXp.amountIn(epoch = 2, value = saved))
    }

    @Test
    fun `unsaved xp is 0`() {
        assertEquals(0.0, GlobalXp.amountIn(epoch = 0, value = ""))
    }

    @Test
    fun `goal keeps its expression`() {
        val goal = GlobalGoal(epoch = 2, amount = 100.0, expression = "%a:b% * 10")

        assertEquals(goal, GlobalGoal.parse(goal.serialize()))
    }

    @Test
    fun `malformed goal is ignored`() {
        assertNull(GlobalGoal.parse(""))
        assertNull(GlobalGoal.parse("1:100.0"))
    }

    @Test
    fun `older epochs stay unclaimed`() {
        val unclaimed = listOf(GlobalXp(epoch = 0, amount = 5.0).serialize())
            .withXp(GlobalXp(epoch = 1, amount = 2.0))
            .withXp(GlobalXp(epoch = 1, amount = 3.0))

        assertEquals(
            listOf(GlobalXp(epoch = 0, amount = 5.0), GlobalXp(epoch = 1, amount = 3.0)),
            unclaimed.map { GlobalXp.parse(it) }
        )
        assertEquals(1, unclaimed.withoutEpoch(0).size)
    }

    @Test
    fun `only recent epochs are kept`() {
        val unclaimed = (0 until 20).fold(emptyList<String>()) { saved, epoch ->
            saved.withXp(GlobalXp(epoch, amount = 1.0))
        }

        assertEquals((10 until 20).toList(), unclaimed.map { GlobalXp.parse(it)?.epoch })
    }

    @Test
    fun `tiny goal needs xp`() {
        assertFalse(isReached(xp = 0.0, required = 0.0000005))
        assertTrue(isReached(xp = 0.0000005, required = 0.0000005))
    }

    @Test
    fun `rounding still reaches goal`() {
        assertTrue(isReached(xp = 99.9999999, required = 100.0))
        assertFalse(isReached(xp = 99.9, required = 100.0))
    }

    @Test
    fun `round keeps epoch with tasks`() {
        val round = GlobalRound(epoch = 4, tasks = listOf("mine:100", "dig:%a:b% * 2"))

        assertEquals(round, GlobalRound.parse(round.serialize()))
        assertNull(GlobalRound.parse(emptyList()))
    }
}
