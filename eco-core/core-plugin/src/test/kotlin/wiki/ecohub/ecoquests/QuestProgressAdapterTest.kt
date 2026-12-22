package wiki.ecohub.ecoquests

import wiki.ecohub.ecoquests.api.event.PlayerQuestCancelEvent
import wiki.ecohub.ecoquests.api.event.PlayerQuestResetEvent
import wiki.ecohub.ecoquests.api.progress.QuestProgressManager
import wiki.ecohub.ecoquests.api.quest.Quest as QuestApi
import wiki.ecohub.ecoquests.core.api.QuestProgressAdapter
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MainThread::class)
class QuestProgressAdapterTest {
    private val miner = quest("miner")
    private val removed = mockk<QuestApi> { every { id } returns "removed" }

    private fun apiOf(services: TestServices): QuestProgressManager =
        QuestProgressAdapter(services.quests, services.progress, services.start)

    @Test
    fun `start once then active`() {
        val services = TestServices(miner)
        val api = apiOf(services)

        assertTrue(api.canStart(services.player, miner))
        assertTrue(api.start(services.player, miner))
        assertFalse(api.start(services.player, miner))
        assertFalse(api.canStart(services.player, miner))
        assertTrue(api.hasStarted(services.player, miner) && api.isActive(services.player, miner))
        assertEquals(listOf(miner), api.getActiveQuests(services.player))
    }

    @Test
    fun `completed quests are listed`() {
        val services = TestServices(miner)
        val api = apiOf(services)
        api.start(services.player, miner)
        services.fake.completed.keys.forEach { services.fake.completed[it] = true }

        services.progress.checkCompletion(services.player, miner)

        assertTrue(api.hasCompleted(services.player, miner))
        assertEquals(listOf(miner), api.getCompletedQuests(services.player))
        assertFalse(api.isActive(services.player, miner))
    }

    @Test
    fun `cancel fires then resets`() {
        val services = TestServices(miner)
        val api = apiOf(services)
        assertFalse(api.cancel(services.player, miner))
        api.start(services.player, miner)

        assertTrue(api.cancel(services.player, miner))

        assertFalse(api.hasStarted(services.player, miner))
        assertEquals(
            listOf(PlayerQuestCancelEvent::class, PlayerQuestResetEvent::class),
            services.events.fired.drop(1).map { it::class }
        )
    }

    @Test
    fun `cancelled cancel keeps quest`() {
        val services = TestServices(miner, events = RecordingEvents { it is PlayerQuestCancelEvent })
        val api = apiOf(services)
        api.start(services.player, miner)

        assertFalse(api.cancel(services.player, miner))
        assertTrue(api.isActive(services.player, miner))
    }

    @Test
    fun `reset clears and fires`() {
        val services = TestServices(miner)
        val api = apiOf(services)
        api.start(services.player, miner)

        api.reset(services.player, miner)

        assertFalse(api.hasStarted(services.player, miner))
        assertEquals(1, services.events.fired.filterIsInstance<PlayerQuestResetEvent>().size)
    }

    @Test
    fun `removed quest reads empty`() {
        val services = TestServices(miner)
        val api = apiOf(services)

        assertFalse(api.start(services.player, removed))
        assertFalse(api.canStart(services.player, removed))
        assertFalse(api.hasStarted(services.player, removed) || api.hasCompleted(services.player, removed))
        assertFalse(api.isActive(services.player, removed) || api.cancel(services.player, removed))
        api.reset(services.player, removed)
        assertTrue(services.events.fired.isEmpty())
    }
}
