package wiki.ecohub.ecoquests

import wiki.ecohub.ecoquests.api.event.QuestResetEvent
import wiki.ecohub.ecoquests.api.limit.QuestLimitsManager
import wiki.ecohub.ecoquests.api.progress.CategoryProgressManager
import wiki.ecohub.ecoquests.api.progress.TaskProgressManager
import wiki.ecohub.ecoquests.api.reset.QuestResetsManager
import wiki.ecohub.ecoquests.categories.service.CategoryService
import wiki.ecohub.ecoquests.core.api.CategoryProgressAdapter
import wiki.ecohub.ecoquests.core.api.QuestResetsAdapter
import wiki.ecohub.ecoquests.core.api.TaskProgressAdapter
import wiki.ecohub.ecoquests.quests.service.CategoryProgressService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MainThread::class)
class ApiAdaptersTest {
    private val mine = template("mine")
    private val dig = template("dig")

    @Test
    fun `task xp is given and read`() {
        val miner = quest("miner", rules = rules(pool = options(mine)))
        val services = TestServices(miner)
        val api: TaskProgressManager = TaskProgressAdapter(services.quests, services.rotation, services.taskProgress)
        services.progress.start(services.player, miner)

        assertEquals(listOf(mine), api.getActiveTasks(miner))
        assertTrue(api.giveXp(services.player, miner, mine, 4.0))
        assertEquals(4.0, api.getXp(services.player, miner, mine))
        assertEquals(10.0, api.getRequiredXp(services.player, miner, mine))
        assertFalse(api.hasCompleted(services.player, miner, mine))

        api.giveXp(services.player, miner, mine, 6.0)
        assertTrue(api.hasCompleted(services.player, miner, mine))
    }

    @Test
    fun `unused task reads empty`() {
        val miner = quest("miner", rules = rules(pool = options(mine)))
        val services = TestServices(miner)
        val api: TaskProgressManager = TaskProgressAdapter(services.quests, services.rotation, services.taskProgress)

        assertFalse(api.giveXp(services.player, miner, dig, 4.0))
        assertEquals(0.0, api.getXp(services.player, miner, dig))
        assertEquals(0.0, api.getRequiredXp(services.player, miner, dig))
    }

    @Test
    fun `category counts quests`() {
        val mining = category("mining")
        val miner = quest("miner", category = mining)
        val digger = quest("digger", category = mining)
        val services = TestServices(digger, miner)
        val progress = CategoryProgressService(services.quests, services.progress, services.events)
        val api: CategoryProgressManager = CategoryProgressAdapter(CategoryService(registryOf(mining)), progress)
        services.progress.start(services.player, miner)
        services.rotation.tasksOf(miner).forEach { services.fake.completed[it.keys] = true }
        services.progress.checkCompletion(services.player, miner)

        assertEquals(1, api.getCompletedCount(services.player, mining))
        assertEquals(1, api.getRemainingCount(services.player, mining))
        assertFalse(api.hasCompleted(services.player, mining))
        assertEquals(0, api.getCompletedCount(services.player, category("farming")))
    }

    @Test
    fun `only resettable quests reset`() {
        val daily = quest("daily", rules = rules(resetTime = 60))
        val forever = quest("forever")
        val services = TestServices(daily, forever)
        val api: QuestResetsManager = QuestResetsAdapter(services.quests, services.resets)

        assertTrue(api.reset(daily))
        assertFalse(api.reset(forever))
        assertEquals(listOf(daily), services.events.fired.filterIsInstance<QuestResetEvent>().map { it.quest })
        assertEquals(60, api.getMinutesUntilReset(daily))
        assertEquals(Int.MAX_VALUE, api.getMinutesUntilReset(forever))
    }

    @Test
    fun `limits come from the service`() {
        val services = TestServices(quest("miner"))
        val api: QuestLimitsManager = services.limits
        services.max = 1

        assertEquals(1, api.getMaxActiveQuests(services.player))
        assertFalse(api.hasReachedMax(services.player))
    }
}
