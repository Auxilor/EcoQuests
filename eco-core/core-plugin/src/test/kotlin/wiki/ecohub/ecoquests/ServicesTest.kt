package wiki.ecohub.ecoquests

import wiki.ecohub.ecoquests.api.limit.QuestLimitsManager
import wiki.ecohub.ecoquests.api.menu.QuestMenusManager
import wiki.ecohub.ecoquests.api.progress.CategoryProgressManager
import wiki.ecohub.ecoquests.api.progress.QuestProgressManager
import wiki.ecohub.ecoquests.api.progress.TaskProgressManager
import wiki.ecohub.ecoquests.api.reset.QuestResetsManager
import wiki.ecohub.ecoquests.categories.service.CategoryService
import wiki.ecohub.ecoquests.core.api.EcoQuestsServices
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class ServicesTest {
    @Test
    fun `every manager is exposed`() {
        val services = TestServices(quest("miner"))
        val categories = CategoryService(registryOf(category()))
        val progress = mockk<QuestProgressManager>()
        val taskProgress = mockk<TaskProgressManager>()
        val categoryProgress = mockk<CategoryProgressManager>()
        val resets = mockk<QuestResetsManager>()
        val limits = mockk<QuestLimitsManager>()
        val menus = mockk<QuestMenusManager>()

        val api = EcoQuestsServices(
            content = EcoQuestsServices.Content(services.quests, categories, services.tasks),
            players = EcoQuestsServices.Players(progress, taskProgress, categoryProgress, resets, limits),
            menus = menus
        )

        assertSame(services.quests, api.quests)
        assertSame(categories, api.categories)
        assertSame(services.tasks, api.tasks)
        assertSame(progress, api.progress)
        assertSame(taskProgress, api.taskProgress)
        assertSame(categoryProgress, api.categoryProgress)
        assertSame(resets, api.resets)
        assertSame(limits, api.limits)
        assertSame(menus, api.menus)
    }

    @Test
    fun `content is found by id`() {
        val miner = quest("miner")
        val services = TestServices(miner)
        val mining = category("mining")
        val categories = CategoryService(registryOf(mining))

        assertEquals(listOf(miner), services.quests.getQuests())
        assertSame(miner, services.quests.getQuest("miner"))
        assertNull(services.quests.getQuest("farmer"))
        assertSame(mining, categories.getCategory("mining"))
        assertEquals(listOf("mine"), services.tasks.getTasks().map { it.id })
        assertNull(services.tasks.getTask("dig"))
    }
}
