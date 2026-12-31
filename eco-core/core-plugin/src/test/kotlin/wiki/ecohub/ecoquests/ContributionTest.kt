package wiki.ecohub.ecoquests

import wiki.ecohub.ecoquests.global.model.Contribution
import wiki.ecohub.ecoquests.global.model.toPlainNumber
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ContributionTest {
    @Test
    fun `percent is share of goal`() {
        assertEquals(20.0, Contribution.fromGoal(xp = 1.0, goal = 5.0).percent)
    }

    @Test
    fun `no goal is no contribution`() {
        assertEquals(Contribution.NONE, Contribution.fromGoal(xp = 1.0, goal = 0.0))
    }

    @Test
    fun `whole numbers have no decimals`() {
        assertEquals("1500000", 1_500_000.0.toPlainNumber().toString())
    }

    @Test
    fun `decimals are rounded to 2`() {
        assertEquals("33.33", (100.0 / 3).toPlainNumber().toString())
    }
}
