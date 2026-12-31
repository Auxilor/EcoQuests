package wiki.ecohub.ecoquests

import wiki.ecohub.ecoquests.api.category.CategoryGuiPosition
import wiki.ecohub.ecoquests.api.quest.QuestResetSettings
import wiki.ecohub.ecoquests.api.quest.QuestTaskOption
import wiki.ecohub.ecoquests.categories.service.CategoryGui
import wiki.ecohub.ecoquests.categories.service.QuestCategory
import wiki.ecohub.ecoquests.quests.model.parseResetSchedule
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ApiModelTest {
    @Test
    fun `quest shows its config`() {
        val mining = category("mining")
        val miner = quest(
            "miner",
            category = mining,
            rules = rules(pool = options(template("a"), template("b")), taskAmount = 1)
        )

        assertEquals("Miner", miner.name)
        assertEquals("mining", miner.categoryId)
        assertEquals(listOf(QuestTaskOption(taskId = "a", xpExpression = "10")), miner.tasks.pool.take(1))
        assertEquals(1, miner.tasks.amount)
        assertEquals(QuestResetSettings(time = -1, schedule = null), miner.reset)
        assertFalse(miner.announcesStart || miner.autoStarts)
        assertTrue(miner.description.isEmpty() && miner.rewardMessages.isEmpty())
        assertTrue(miner.gui.isEnabled)
    }

    @Test
    fun `reset settings resettable`() {
        val schedule = parseResetSchedule(type = "daily", time = "00:00", day = null, timezone = "UTC")

        assertFalse(QuestResetSettings(time = -1, schedule = null).isResettable)
        assertTrue(QuestResetSettings(time = 0, schedule = null).isResettable)
        assertTrue(QuestResetSettings(time = -1, schedule = schedule).isResettable)
    }

    @Test
    fun `category shows its config`() {
        val position = CategoryGuiPosition(row = 2, column = 3)
        val mining = QuestCategory(
            id = "mining",
            name = "Mining",
            gui = CategoryGui(showsInGui = false, position = position, item = mockk(), lore = listOf("&fLore")),
            effects = null
        )

        assertFalse(mining.showsInGui)
        assertEquals(listOf("&fLore"), mining.guiLore)
        assertEquals(position, mining.guiPosition)
    }
}
