package wiki.ecohub.ecoquests

import wiki.ecohub.ecoquests.api.event.PlayerQuestCompleteEvent
import wiki.ecohub.ecoquests.api.event.PlayerTaskCompleteEvent
import wiki.ecohub.ecoquests.api.event.PlayerTaskExpGainEvent
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TaskProgressServiceTest {
    private val miner = quest("miner")

    private fun services(events: RecordingEvents = RecordingEvents()): TestServices {
        val services = TestServices(miner, events = events)

        services.progress.start(services.player, miner)
        services.events.fired.clear()

        return services
    }

    @Test
    fun `gain fires then gives`() {
        val services = services()
        val task = services.rotation.tasksOf(miner).single()

        services.taskProgress.gainExperience(services.player, task, 4.0)

        val gained = services.events.fired.filterIsInstance<PlayerTaskExpGainEvent>().single()

        assertEquals(4.0, gained.amount)
        assertEquals(4.0, services.taskProgress.experience(services.player, task))
    }

    @Test
    fun `cancelled gain gives nothing`() {
        val services = services(RecordingEvents { it is PlayerTaskExpGainEvent })
        val task = services.rotation.tasksOf(miner).single()

        services.taskProgress.gainExperience(services.player, task, 4.0)

        assertEquals(0.0, services.taskProgress.experience(services.player, task))
    }

    @Test
    fun `reaching xp completes all`() {
        val services = services()
        val task = services.rotation.tasksOf(miner).single()

        services.taskProgress.giveExperience(services.player, task, 25.0)

        assertEquals(10.0, services.taskProgress.experience(services.player, task))
        assertTrue(services.taskProgress.isCompleted(services.player, task))
        assertEquals(1, services.events.fired.filterIsInstance<PlayerTaskCompleteEvent>().size)
        assertEquals(1, services.events.fired.filterIsInstance<PlayerQuestCompleteEvent>().size)
    }

    @Test
    fun `completed task takes no xp`() {
        val services = services()
        val task = services.rotation.tasksOf(miner).single()
        services.taskProgress.giveExperience(services.player, task, 10.0)
        services.events.fired.clear()

        services.taskProgress.giveExperience(services.player, task, 10.0)

        assertTrue(services.events.fired.isEmpty())
    }

    @Test
    fun `requirement is stored`() {
        val services = services()
        val task = services.rotation.tasksOf(miner).single()

        assertEquals(10.0, services.taskProgress.required(services.player, task))
        assertEquals("10", services.fake.expressions[task.keys])
    }

    @Test
    fun `requirement under 1 is 1`() {
        val broken = quest("broken", rules = rules(pool = options(template(), xp = "0")))
        val services = TestServices(broken)
        val task = services.rotation.tasksOf(broken).single()

        assertEquals(1.0, services.taskProgress.required(services.player, task))
        assertEquals(null, services.fake.required[task.keys])
    }

    @Test
    fun `no xp before start`() {
        val services = TestServices(miner)
        val task = services.rotation.tasksOf(miner).single()
        services.fake.xp[task.keys] = 3.0

        assertEquals(0.0, services.taskProgress.experience(services.player, task))
    }

    @Test
    fun `no gain before start`() {
        val services = TestServices(miner)
        val task = services.rotation.tasksOf(miner).single()

        services.taskProgress.gainExperience(services.player, task, 25.0)

        assertTrue(services.events.fired.isEmpty())
    }
}
