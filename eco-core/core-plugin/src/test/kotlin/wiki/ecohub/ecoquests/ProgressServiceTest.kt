package wiki.ecohub.ecoquests

import wiki.ecohub.ecoquests.api.event.PlayerQuestCompleteEvent
import wiki.ecohub.ecoquests.api.event.PlayerQuestStartEvent
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MainThread::class)
class ProgressServiceTest {
    private val miner = quest("miner", rules = rules(pool = options(template("mine"), template("dig"))))
    private val services = TestServices(miner)
    private val player = services.player

    @Test
    fun `start marks and fires`() {
        services.progress.start(player, miner)

        assertTrue(services.progress.isActive(player, miner))
        val started = services.events.fired.filterIsInstance<PlayerQuestStartEvent>().single()

        assertEquals(miner, started.quest)
        assertEquals(0, services.progress.minutesSince(player, miner.keys.started))
    }

    @Test
    fun `start twice fires once`() {
        services.progress.start(player, miner)
        services.progress.start(player, miner)

        assertEquals(1, services.events.fired.size)
    }

    @Test
    fun `start clears old task xp`() {
        val task = services.rotation.tasksOf(miner).first()
        services.fake.xp[task.keys] = 5.0

        services.progress.start(player, miner)

        assertEquals(0.0, services.fake.xp[task.keys])
    }

    @Test
    fun `completes once all tasks are`() {
        services.progress.start(player, miner)
        val (first, second) = services.rotation.tasksOf(miner)
        services.fake.completed[first.keys] = true

        services.progress.checkCompletion(player, miner)
        assertFalse(services.progress.hasCompleted(player, miner))

        services.fake.completed[second.keys] = true
        services.progress.checkCompletion(player, miner)
        services.progress.checkCompletion(player, miner)

        assertTrue(services.progress.hasCompleted(player, miner))
        assertEquals(1, services.events.fired.filterIsInstance<PlayerQuestCompleteEvent>().size)
        assertEquals(listOf(miner), services.completions)
    }

    @Test
    fun `reset clears progress`() {
        services.progress.start(player, miner)

        services.progress.reset(player, miner)

        assertFalse(services.progress.hasStarted(player, miner))
        assertTrue(services.progress.activeQuests(player).isEmpty())
    }

    @Test
    fun `new epoch makes progress stale`() {
        services.progress.start(player, miner)

        services.resets.reset(miner)

        assertFalse(services.progress.hasStarted(player, miner))
    }

    @Test
    fun `task needs quest started`() {
        val task = services.rotation.tasksOf(miner).first()
        services.fake.completed[task.keys] = true

        assertFalse(services.progress.isTaskCompleted(player, task))
    }
}
