package com.willfp.ecoquests.global

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class ContributionTest {
    @Test
    fun `percent is share of goal`() {
        assertEquals(expected = 20.0, actual = Contribution.fromGoal(xp = 1.0, goal = 5.0).percent)
    }

    @Test
    fun `no goal is no contribution`() {
        assertEquals(expected = Contribution.NONE, actual = Contribution.fromGoal(xp = 1.0, goal = 0.0))
    }

    @Test
    fun `whole numbers have no decimals`() {
        assertEquals(expected = "1500000", actual = 1_500_000.0.toPlainNumber().toString())
    }

    @Test
    fun `decimals are rounded to 2`() {
        assertEquals(expected = "33.33", actual = (100.0 / 3).toPlainNumber().toString())
    }
}
